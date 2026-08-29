package com.x10think.erc.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Backs safe DREC ID generation (spec section 12/47). Each CONFIRM inserts
 * exactly one row here inside the same transaction that sets projects.drec_code;
 * the AUTO_INCREMENT id plus the unique project_id constraint guarantee no two
 * concurrent confirmations can ever produce the same DREC number, without
 * relying on application-layer max()+1 logic.
 */
@Entity
@Table(name = "drec_sequence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DrecSequence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false, unique = true)
    private Project project;
}
