package com.x10think.erc.service;

import com.x10think.erc.entity.Employee;
import com.x10think.erc.entity.Payment;
import com.x10think.erc.entity.Project;
import com.x10think.erc.exception.ResourceNotFoundException;
import com.x10think.erc.mapper.ProjectMapper;
import com.x10think.erc.repository.PaymentRepository;
import com.x10think.erc.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Backs the shared GET /api/projects/{id} detail endpoint (spec section 37).
 * The DTO shape returned depends entirely on the caller's actual
 * JWT-derived role, never a client-supplied parameter - this is the
 * dispatch point for the approved payment-access rule.
 *
 * PaymentRepository is read here ONLY inside the ACCOUNTS branch, which is
 * only reachable when employee.getRole() == ACCOUNTS (verified server-side
 * from the authenticated principal, per Phase 3). BD and Technical requests
 * to this same endpoint never execute that branch and never construct a
 * Payment-bearing DTO - this holds regardless of what payload a BD/Technical
 * caller sends, since the branch selection isn't influenced by request data.
 */
@Service
@RequiredArgsConstructor
public class ProjectQueryService {

    private final ProjectRepository projectRepository;
    private final PaymentRepository paymentRepository;

    @Transactional(readOnly = true)
    public Object getDetailForRole(Long projectId, Employee employee) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project not found: " + projectId));

        return switch (employee.getRole()) {
            case BUSINESS_DEVELOPMENT -> ProjectMapper.toBdDetail(project);
            case TECHNICAL -> ProjectMapper.toTechnicalDetail(project);
            case ACCOUNTS -> {
                Payment payment = paymentRepository.findByProjectId(projectId).orElse(null);
                yield ProjectMapper.toAccountsDetail(project, payment);
            }
            case ADMIN -> ProjectMapper.toBdDetail(project); // placeholder until admin views exist (spec section 44)
        };
    }
}
