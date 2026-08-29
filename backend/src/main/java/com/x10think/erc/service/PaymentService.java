package com.x10think.erc.service;

import com.x10think.erc.dto.response.PaymentHistoryResponseDTO;
import com.x10think.erc.dto.response.ProjectDetailDTO_Accounts;
import com.x10think.erc.dto.response.ProjectSummaryDTO_Accounts;
import com.x10think.erc.entity.*;
import com.x10think.erc.exception.InvalidStateTransitionException;
import com.x10think.erc.exception.ResourceNotFoundException;
import com.x10think.erc.mapper.PaymentMapper;
import com.x10think.erc.mapper.ProjectMapper;
import com.x10think.erc.repository.NotificationRepository;
import com.x10think.erc.repository.PaymentRepository;
import com.x10think.erc.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ACCESS BOUNDARY: this service is the only place PaymentRepository is
 * injected outside ProjectQueryService's ACCOUNTS branch (Phase 5). Every
 * public method here is called exclusively from PaymentController, which is
 * entirely @PreAuthorize("hasRole('ACCOUNTS')") - per the approved
 * requirement, no BD or Technical code path reaches any method in this class.
 *
 * Implements spec sections 16-18: payment processing on projects BD has
 * already activated, and completing payment notifies Technical and makes
 * the project visible in Technical's Project list (via the paymentStatus
 * filter already defined on ProjectRepository in Phase 2).
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final Map<ProjectPaymentStatus, Set<ProjectPaymentStatus>> LEGAL_TRANSITIONS = Map.of(
            ProjectPaymentStatus.NOT_APPLICABLE, Set.of(ProjectPaymentStatus.PENDING, ProjectPaymentStatus.COMPLETE),
            ProjectPaymentStatus.PENDING, Set.of(ProjectPaymentStatus.COMPLETE)
    );

    private final ProjectRepository projectRepository;
    private final PaymentRepository paymentRepository;
    private final NotificationRepository notificationRepository;
    private final AuditLogService auditLogService;

    // ---- Accounts list views (spec sections 16-18) ----

    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO_Accounts> listIncoming() {
        return projectRepository
                .findByStatusAndPaymentStatus(ProjectStatus.ACTIVE, ProjectPaymentStatus.NOT_APPLICABLE)
                .stream().map(ProjectMapper::toAccountsSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO_Accounts> listPending() {
        return projectRepository
                .findByStatusAndPaymentStatus(ProjectStatus.ACTIVE, ProjectPaymentStatus.PENDING)
                .stream().map(ProjectMapper::toAccountsSummary).toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectSummaryDTO_Accounts> listComplete() {
        return projectRepository
                .findByStatusAndPaymentStatus(ProjectStatus.ACTIVE, ProjectPaymentStatus.COMPLETE)
                .stream().map(ProjectMapper::toAccountsSummary).toList();
    }

    // ---- Payment detail / "history" (spec section 37 - Accounts only) ----

    @Transactional(readOnly = true)
    public PaymentHistoryResponseDTO getPayment(Long projectId) {
        Payment payment = paymentRepository.findByProjectId(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("No payment has been recorded for this project yet"));
        return PaymentMapper.toDto(payment);
    }

    // ---- Set payment status (spec sections 17-18, 46) ----

    @Transactional
    public ProjectDetailDTO_Accounts setPaymentStatus(Long projectId, PaymentRecordStatus target, Employee employee) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

        if (project.getStatus() != ProjectStatus.ACTIVE) {
            throw new InvalidStateTransitionException(
                    "Payment can only be recorded once Business Development has activated this project");
        }

        ProjectPaymentStatus previous = project.getPaymentStatus();
        ProjectPaymentStatus targetStatus = ProjectPaymentStatus.valueOf(target.name());

        if (!LEGAL_TRANSITIONS.getOrDefault(previous, Set.of()).contains(targetStatus)) {
            throw new InvalidStateTransitionException(
                    "Cannot move payment status from " + previous + " to " + targetStatus);
        }

        project.setPaymentStatus(targetStatus);
        projectRepository.save(project); // @Version bump - concurrent Accounts edits are caught, not silently lost

        Payment payment = paymentRepository.findByProjectId(projectId)
                .orElseGet(() -> Payment.builder().project(project).build());
        payment.setStatus(target);
        payment.setUpdatedBy(employee);
        paymentRepository.save(payment);

        auditLogService.record(employee, project, "PAYMENT_STATUS_CHANGE",
                previous.name(), targetStatus.name(), null);

        if (targetStatus == ProjectPaymentStatus.COMPLETE) {
            // Spec section 18/29: Technical is notified, and becomes able to see
            // this project the moment this transaction commits, via the
            // paymentStatus filter already applied in ProjectRepository - no
            // separate "reveal to Technical" step exists or is needed.
            notificationRepository.save(Notification.builder()
                    .recipientRole(EmployeeRole.TECHNICAL)
                    .project(project)
                    .message("Payment completed for project " + project.getDrecCode()
                            + ". Project is ready for technical processing.")
                    .build());
        }

        return ProjectMapper.toAccountsDetail(project, payment);
    }
}
