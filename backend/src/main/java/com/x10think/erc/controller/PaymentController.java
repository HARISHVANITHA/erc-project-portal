package com.x10think.erc.controller;

import com.x10think.erc.dto.request.PaymentStatusRequestDTO;
import com.x10think.erc.dto.response.PaymentHistoryResponseDTO;
import com.x10think.erc.dto.response.ProjectDetailDTO_Accounts;
import com.x10think.erc.dto.response.ProjectSummaryDTO_Accounts;
import com.x10think.erc.entity.PaymentRecordStatus;
import com.x10think.erc.security.CustomUserDetails;
import com.x10think.erc.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Every endpoint here is @PreAuthorize("hasRole('ACCOUNTS')") - this is the
 * live enforcement of the approved payment-access requirement. A BD or
 * Technical token presented to any of these gets 403 before PaymentService
 * ever runs, per spec section 27 (backend is the authoritative boundary,
 * never just a hidden frontend button).
 */
@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ACCOUNTS')")
public class PaymentController {

    private final PaymentService paymentService;

    @GetMapping("/accounts/incoming")
    public List<ProjectSummaryDTO_Accounts> incoming() {
        return paymentService.listIncoming();
    }

    @GetMapping("/accounts/pending-payment")
    public List<ProjectSummaryDTO_Accounts> pendingPayment() {
        return paymentService.listPending();
    }

    @GetMapping("/accounts/complete-payment")
    public List<ProjectSummaryDTO_Accounts> completePayment() {
        return paymentService.listComplete();
    }

    @GetMapping("/{id}/payment")
    public PaymentHistoryResponseDTO payment(@PathVariable Long id) {
        return paymentService.getPayment(id);
    }

    // Alias, per spec section 26's example API list. The current schema
    // stores one current-state payment record rather than a row-per-change
    // ledger (Phase 0 clarification), so this returns the same record as
    // GET /{id}/payment; if a full payment audit trail is added later this
    // becomes the endpoint that returns the list instead.
    @GetMapping("/{id}/payment-history")
    public PaymentHistoryResponseDTO paymentHistory(@PathVariable Long id) {
        return paymentService.getPayment(id);
    }

    @PutMapping("/{id}/payment-status")
    public ProjectDetailDTO_Accounts updatePaymentStatus(
            @PathVariable Long id,
            @Valid @RequestBody PaymentStatusRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return paymentService.setPaymentStatus(
                id, PaymentRecordStatus.valueOf(request.status()), principal.getEmployee());
    }
}
