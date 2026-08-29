package com.x10think.erc.entity;

import jakarta.persistence.*;
import lombok.*;

/** Reference table (spec section 22/44) - new test types are added as rows,
 *  never as a schema/enum change. */
@Entity
@Table(name = "test_types")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TestType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String code;

    @Column(nullable = false, length = 120)
    private String label;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private boolean active = true;
}
