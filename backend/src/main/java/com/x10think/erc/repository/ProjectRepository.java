package com.x10think.erc.repository;

import com.x10think.erc.entity.Project;
import com.x10think.erc.entity.ProjectPaymentStatus;
import com.x10think.erc.entity.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByDrecCode(String drecCode);

    boolean existsByDrecCode(String drecCode);

    Optional<Project> findByQuotationId(Long quotationId);

    // BD "Following Project" list (spec section 8)
    List<Project> findByStatus(ProjectStatus status);

    // Accounts "Project" list - active projects awaiting a payment decision
    // (spec section 16). Accounts is the only caller of this method; the
    // paymentStatus filter is a workflow query, not a data-exposure decision -
    // see PaymentService for the actual access-control boundary.
    List<Project> findByStatusAndPaymentStatus(ProjectStatus status, ProjectPaymentStatus paymentStatus);

    /**
     * Technical's "Project" list (spec section 20): projects that have been
     * activated AND for which Accounts has completed payment. This is the
     * one place paymentStatus is read on behalf of Technical - it is used
     * purely as a filter predicate here and its value is never returned to
     * the caller (TechnicalProjectService maps results to a DTO with no
     * payment field at all, per the approved access-control requirement).
     */
    List<Project> findByStatusAndPaymentStatusOrderByActivatedAtDesc(
            ProjectStatus status, ProjectPaymentStatus paymentStatus);
}
