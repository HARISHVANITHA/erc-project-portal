package com.x10think.erc.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * The single project row that persists across the entire BD -> Accounts ->
 * Technical workflow (spec section 14/45.5) - drecCode never changes once set.
 *
 * paymentStatus is intentionally on this entity (mirrors the DB column used
 * for Technical-visibility gating) but per the approved access-control
 * requirement it must NEVER be copied into a BD- or Technical-facing DTO.
 * Only the Accounts-facing mapper and the internal repository query that
 * filters Technical's project list are allowed to read this field.
 */
@Entity
@Table(name = "projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "drec_code", unique = true, length = 20)
    private String drecCode; // null until CONFIRM

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quotation_id", nullable = false, unique = true)
    private Quotation quotation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private ProjectStatus status = ProjectStatus.FOLLOWING_UP;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 30)
    @Builder.Default
    private ProjectPaymentStatus paymentStatus = ProjectPaymentStatus.NOT_APPLICABLE;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "activated_at")
    private Instant activatedAt;

    @Version
    @Column(nullable = false)
    @Builder.Default
    private Long version = 0L;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }
}
