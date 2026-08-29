package com.x10think.erc.repository;

import com.x10think.erc.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * ACCESS BOUNDARY: this repository must only ever be injected into
 * Accounts-facing services (PaymentService, called only from endpoints
 * annotated @PreAuthorize("hasRole('ACCOUNTS')")). Do not inject this
 * repository into any BD or Technical service or controller - per the
 * approved requirement, payment data (including the coarse status) must
 * never reach those roles through any code path.
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByProjectId(Long projectId);
}
