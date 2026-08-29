package com.x10think.erc.service;

import com.x10think.erc.dto.request.FollowUpRequestDTO;
import com.x10think.erc.dto.response.*;
import com.x10think.erc.entity.*;
import com.x10think.erc.exception.InvalidStateTransitionException;
import com.x10think.erc.exception.ResourceNotFoundException;
import com.x10think.erc.mapper.FollowUpMapper;
import com.x10think.erc.mapper.ProjectMapper;
import com.x10think.erc.mapper.ProjectStatusHistoryMapper;
import com.x10think.erc.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Business Development's Following Project / Project workflow (spec sections
 * 8-14, 45-46). This is the one place project state transitions happen -
 * every transition is checked against LEGAL_TRANSITIONS before anything is
 * written, so an illegal jump (e.g. COMPLETE -> FOLLOWING_UP, or skipping
 * straight to ACTIVE) is rejected with 409 rather than silently applied.
 */
@Service
@RequiredArgsConstructor
public class ProjectWorkflowService {

    private static final Map<ProjectStatus, Set<ProjectStatus>> LEGAL_TRANSITIONS = Map.of(
            ProjectStatus.FOLLOWING_UP, Set.of(ProjectStatus.CLOSED, ProjectStatus.CONFIRMED),
            ProjectStatus.CONFIRMED, Set.of(ProjectStatus.ACTIVE)
    );

    private final ProjectRepository projectRepository;
    private final ProjectFollowupRepository followupRepository;
    private final ProjectStatusHistoryRepository statusHistoryRepository;
    private final DrecSequenceRepository drecSequenceRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogService auditLogService;

    // ---- BD list views (spec sections 8, 13) ----

    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO_BD> listFollowing() {
        return projectRepository.findByStatus(ProjectStatus.FOLLOWING_UP).stream()
                .map(ProjectMapper::toBdSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO_BD> listForConfirmation() {
        return projectRepository.findByStatus(ProjectStatus.CONFIRMED).stream()
                .map(ProjectMapper::toBdSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO_BD> listCurrent() {
        return projectRepository.findByStatus(ProjectStatus.ACTIVE).stream()
                .map(ProjectMapper::toBdSummary).toList();
    }

    // ---- Follow-ups (spec section 9) ----

    @Transactional
    public List<FollowUpDTO> addFollowUp(Long projectId, FollowUpRequestDTO request, Employee employee) {
        Project project = getProjectOrThrow(projectId);

        if (project.getStatus() != ProjectStatus.FOLLOWING_UP) {
            throw new InvalidStateTransitionException(
                    "Follow-ups can only be added while a project is Following Up (current status: "
                            + project.getStatus() + ")");
        }

        followupRepository.save(ProjectFollowup.builder()
                .project(project)
                .followUpDate(request.followUpDate())
                .reason(request.reason())
                .employee(employee)
                .build());

        auditLogService.record(employee, project, "FOLLOW_UP_ADDED", null, null,
                "Follow-up added: " + request.reason());

        return listFollowUps(projectId);
    }

    @Transactional(readOnly = true)
    public List<FollowUpDTO> listFollowUps(Long projectId) {
        return followupRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream()
                .map(FollowUpMapper::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectStatusHistoryDTO> listStatusHistory(Long projectId) {
        return statusHistoryRepository.findByProjectIdOrderByChangedAtAsc(projectId).stream()
                .map(ProjectStatusHistoryMapper::toDto).toList();
    }

    // ---- Status transitions (spec sections 10-12, 46) ----

    @Transactional
    public ProjectDetailDTO_BD changeStatus(Long projectId, ProjectStatus target, Employee employee) {
        Project project = getProjectOrThrow(projectId);
        ProjectStatus previous = project.getStatus();
        assertLegalTransition(previous, target);

        project.setStatus(target);

        if (target == ProjectStatus.CONFIRMED) {
            project.setConfirmedAt(Instant.now());
            // AUTO_INCREMENT insert is the concurrency-safe uniqueness
            // guarantee (spec section 12/47) - two simultaneous CONFIRMs
            // cannot receive the same id, without needing app-level locking.
            DrecSequence sequence = drecSequenceRepository.save(
                    DrecSequence.builder().project(project).build());
            project.setDrecCode("DREC " + sequence.getId());
        }

        projectRepository.save(project); // @Version bump detects concurrent edits

        statusHistoryRepository.save(ProjectStatusHistory.builder()
                .project(project)
                .previousStatus(previous.name())
                .newStatus(target.name())
                .changedBy(employee)
                .build());

        auditLogService.record(employee, project, "STATUS_CHANGE", previous.name(), target.name(), null);

        return ProjectMapper.toBdDetail(project);
    }

    // ---- BD final review -> ACTIVE (spec sections 13-14) ----

    @Transactional
    public ProjectDetailDTO_BD activate(Long projectId, Employee employee) {
        Project project = getProjectOrThrow(projectId);
        ProjectStatus previous = project.getStatus();
        assertLegalTransition(previous, ProjectStatus.ACTIVE);

        project.setStatus(ProjectStatus.ACTIVE);
        project.setActivatedAt(Instant.now());
        projectRepository.save(project);

        statusHistoryRepository.save(ProjectStatusHistory.builder()
                .project(project)
                .previousStatus(previous.name())
                .newStatus(ProjectStatus.ACTIVE.name())
                .changedBy(employee)
                .build());

        auditLogService.record(employee, project, "PROJECT_ACTIVATED", previous.name(),
                ProjectStatus.ACTIVE.name(), "Project handed to Accounts and Technical");

        // Notifications to the two receiving departments (spec section 14/29).
        // Full read/mark-as-read UI lands in Phase 8; the write path belongs
        // here since this is the exact event that produces them.
        notificationRepository.save(Notification.builder()
                .recipientRole(EmployeeRole.ACCOUNTS)
                .project(project)
                .message("New project " + project.getDrecCode() + " is ready for payment processing.")
                .build());

        notificationRepository.save(Notification.builder()
                .recipientRole(EmployeeRole.TECHNICAL)
                .project(project)
                .message("New project " + project.getDrecCode() + " is available.")
                .build());

        return ProjectMapper.toBdDetail(project);
    }

    private void assertLegalTransition(ProjectStatus from, ProjectStatus to) {
        if (!LEGAL_TRANSITIONS.getOrDefault(from, Set.of()).contains(to)) {
            throw new InvalidStateTransitionException(
                    "Cannot move a project from " + from + " to " + to);
        }
    }

    private Project getProjectOrThrow(Long projectId) {
        return projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));
    }
}
