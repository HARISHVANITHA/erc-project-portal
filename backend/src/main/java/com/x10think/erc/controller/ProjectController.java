package com.x10think.erc.controller;

import com.x10think.erc.dto.request.FollowUpRequestDTO;
import com.x10think.erc.dto.request.StatusChangeRequestDTO;
import com.x10think.erc.dto.response.*;
import com.x10think.erc.entity.ProjectStatus;
import com.x10think.erc.security.CustomUserDetails;
import com.x10think.erc.service.AuditLogService;
import com.x10think.erc.service.ProjectQueryService;
import com.x10think.erc.service.ProjectWorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectWorkflowService workflowService;
    private final ProjectQueryService queryService;
    private final AuditLogService auditLogService;

    // ---- BD list views (spec sections 8, 13) ----

    @GetMapping("/following")
    @PreAuthorize("hasRole('BUSINESS_DEVELOPMENT')")
    public List<ProjectSummaryDTO_BD> following() {
        return workflowService.listFollowing();
    }

    @GetMapping("/for-confirmation")
    @PreAuthorize("hasRole('BUSINESS_DEVELOPMENT')")
    public List<ProjectSummaryDTO_BD> forConfirmation() {
        return workflowService.listForConfirmation();
    }

    @GetMapping("/current")
    @PreAuthorize("hasRole('BUSINESS_DEVELOPMENT')")
    public List<ProjectSummaryDTO_BD> current() {
        return workflowService.listCurrent();
    }

    // ---- Shared detail view - DTO shape depends on caller's role (spec section 37) ----

    @GetMapping("/{id}")
    public Object detail(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        return queryService.getDetailForRole(id, principal.getEmployee());
    }

    @GetMapping("/{id}/follow-ups")
    public List<FollowUpDTO> followUps(@PathVariable Long id) {
        return workflowService.listFollowUps(id);
    }

    @GetMapping("/{id}/status-history")
    public List<ProjectStatusHistoryDTO> statusHistory(@PathVariable Long id) {
        return workflowService.listStatusHistory(id);
    }

    // Access-gated per role (same rule as documents, Phase 9) and filtered
    // to exclude payment-related entries for anyone but Accounts (spec
    // section 35/37 - see AuditLogService for why the filter is necessary).
    @GetMapping("/{id}/audit-log")
    public List<AuditLogDTO> auditLog(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        return auditLogService.listForProject(id, principal.getEmployee());
    }

    // ---- BD workflow actions (spec sections 9-14) ----

    @PutMapping("/{id}/follow-up")
    @PreAuthorize("hasRole('BUSINESS_DEVELOPMENT')")
    public List<FollowUpDTO> addFollowUp(
            @PathVariable Long id,
            @Valid @RequestBody FollowUpRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return workflowService.addFollowUp(id, request, principal.getEmployee());
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('BUSINESS_DEVELOPMENT')")
    public ProjectDetailDTO_BD changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusChangeRequestDTO request,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return workflowService.changeStatus(id, ProjectStatus.valueOf(request.status()), principal.getEmployee());
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('BUSINESS_DEVELOPMENT')")
    public ProjectDetailDTO_BD activate(
            @PathVariable Long id,
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return workflowService.activate(id, principal.getEmployee());
    }
}
