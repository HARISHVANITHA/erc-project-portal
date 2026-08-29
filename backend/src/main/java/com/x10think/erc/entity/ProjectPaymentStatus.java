package com.x10think.erc.entity;

/** Mirrors projects.payment_status ENUM - the coarse, internal-only flag used
 *  for Technical-visibility gating (spec section 18). Per the approved
 *  access-control requirement this value is never serialized into any
 *  BD or Technical-facing DTO. */
public enum ProjectPaymentStatus {
    NOT_APPLICABLE,
    PENDING,
    COMPLETE
}
