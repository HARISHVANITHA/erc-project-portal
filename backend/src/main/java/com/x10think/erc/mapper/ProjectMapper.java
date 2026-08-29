package com.x10think.erc.mapper;

import com.x10think.erc.dto.response.*;
import com.x10think.erc.entity.Payment;
import com.x10think.erc.entity.Project;

/**
 * Central place where Project entities become role-specific DTOs.
 *
 * This is the enforcement point for the approved payment-access requirement:
 * toBdDetail/toTechnicalDetail never read project.getPaymentStatus() or any
 * Payment entity, and the DTOs they return have no field to put it in even
 * if a future edit tried. Only toAccountsDetail reads payment data, and it
 * requires a Payment argument the BD/Technical call sites never have access to.
 */
public final class ProjectMapper {

    private ProjectMapper() {
    }

    public static ProjectDetailDTO_BD toBdDetail(Project p) {
        return new ProjectDetailDTO_BD(
                p.getId(),
                p.getDrecCode(),
                p.getStatus().name(),
                p.getQuotation().getClientName(),
                p.getQuotation().getClientEmail(),
                p.getQuotation().getClientLocation(),
                p.getQuotation().getClientContact(),
                p.getQuotation().getJobDescription().getLabel(),
                p.getQuotation().getDocument().getId(),
                p.getConfirmedAt(),
                p.getActivatedAt(),
                p.getCreatedAt()
        );
    }

    public static ProjectDetailDTO_Technical toTechnicalDetail(Project p) {
        return new ProjectDetailDTO_Technical(
                p.getId(),
                p.getDrecCode(),
                p.getStatus().name(),
                p.getQuotation().getClientName(),
                p.getQuotation().getClientEmail(),
                p.getQuotation().getClientLocation(),
                p.getQuotation().getClientContact(),
                p.getQuotation().getJobDescription().getLabel(),
                p.getQuotation().getDocument().getId(),
                p.getActivatedAt()
        );
    }

    /** The only mapper method permitted to touch payment data - called
     *  exclusively from a controller/service already gated to ACCOUNTS. */
    public static ProjectDetailDTO_Accounts toAccountsDetail(Project p, Payment payment) {
        return new ProjectDetailDTO_Accounts(
                p.getId(),
                p.getDrecCode(),
                p.getStatus().name(),
                p.getQuotation().getClientName(),
                p.getQuotation().getClientEmail(),
                p.getQuotation().getClientLocation(),
                p.getQuotation().getClientContact(),
                p.getQuotation().getJobDescription().getLabel(),
                p.getQuotation().getDocument().getId(),
                p.getConfirmedAt(),
                p.getActivatedAt(),
                payment != null ? payment.getStatus().name() : null,
                payment != null ? payment.getUpdatedBy().getFullName() : null,
                payment != null ? payment.getUpdatedAt() : null
        );
    }

    public static ProjectSummaryDTO_BD toBdSummary(Project p) {
        return new ProjectSummaryDTO_BD(
                p.getId(),
                p.getDrecCode(),
                p.getStatus().name(),
                p.getQuotation().getClientName(),
                p.getQuotation().getClientLocation(),
                p.getQuotation().getJobDescription().getLabel()
        );
    }

    public static ProjectSummaryDTO_Technical toTechnicalSummary(Project p) {
        return new ProjectSummaryDTO_Technical(
                p.getId(),
                p.getDrecCode(),
                p.getQuotation().getClientName(),
                p.getQuotation().getClientLocation(),
                p.getQuotation().getJobDescription().getLabel()
        );
    }

    public static ProjectSummaryDTO_Accounts toAccountsSummary(Project p) {
        return new ProjectSummaryDTO_Accounts(
                p.getId(),
                p.getDrecCode(),
                p.getQuotation().getClientName(),
                p.getQuotation().getClientContact(),
                p.getQuotation().getClientEmail(),
                p.getPaymentStatus().name()
        );
    }
}
