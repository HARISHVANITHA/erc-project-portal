package com.x10think.erc.service;

import com.x10think.erc.dto.response.AuditLogDTO;
import com.x10think.erc.entity.*;
import com.x10think.erc.exception.ResourceNotFoundException;
import com.x10think.erc.mapper.AuditLogMapper;
import com.x10think.erc.repository.AuditLogRepository;
import com.x10think.erc.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Single write path for audit_logs - immutable, append-only (spec section
 * 35). Every write here is an INSERT of a fresh entity; nothing in this
 * class, or anywhere else in the codebase (verified by grep during Phase
 * 11), fetches-then-mutates or deletes an AuditLog row.
 */
@Service
@RequiredArgsConstructor
public class AuditLogService {

    /**
     * IMPORTANT (found during the Phase 11 review): PAYMENT_STATUS_CHANGE
     * entries store the actual PENDING/COMPLETE/NOT_APPLICABLE values in
     * previousValue/newValue. Exposing the audit trail to BD or Technical
     * without filtering these out would leak exactly the payment data the
     * approved access-control requirement excludes them from - the same
     * boundary enforced elsewhere via missing DTO fields (Phase 2) and
     * @PreAuthorize (Phase 6) has to be enforced here too, by filtering
     * which log entries are even included in the response.
     */
    private static final Set<String> ACCOUNTS_ONLY_ACTIONS = Set.of("PAYMENT_STATUS_CHANGE");

    private final AuditLogRepository auditLogRepository;
    private final ProjectRepository projectRepository;

    public void record(Employee employee, Project project, String action,
                        String previousValue, String newValue, String description) {
        auditLogRepository.save(AuditLog.builder()
                .employee(employee)
                .project(project)
                .action(action)
                .previousValue(previousValue)
                .newValue(newValue)
                .description(description)
                .build());
    }

    /**
     * Backs each project's activity timeline (spec section 37). Access uses
     * the same per-role project-visibility rule as documents (Phase 9);
     * payment-related entries are additionally stripped for anyone who
     * isn't Accounts, regardless of whether they can see the project at all.
     */
    @Transactional(readOnly = true)
    public List<AuditLogDTO> listForProject(Long projectId, Employee viewer) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

        assertCanView(project, viewer);

        return auditLogRepository.findByProjectIdOrderByCreatedAtAsc(projectId).stream()
                .filter(log -> viewer.getRole() == EmployeeRole.ACCOUNTS
                        || !ACCOUNTS_ONLY_ACTIONS.contains(log.getAction()))
                .map(AuditLogMapper::toDto)
                .toList();
    }

    private void assertCanView(Project project, Employee viewer) {
        boolean allowed = switch (viewer.getRole()) {
            case BUSINESS_DEVELOPMENT, ADMIN -> true;
            case ACCOUNTS -> project.getStatus() == ProjectStatus.ACTIVE;
            case TECHNICAL -> project.getStatus() == ProjectStatus.ACTIVE
                    && project.getPaymentStatus() == ProjectPaymentStatus.COMPLETE;
        };

        if (!allowed) {
            throw new AccessDeniedException("You do not have access to this project's history yet");
        }
    }
}
