package com.x10think.erc.entity;

/** Mirrors projects.status ENUM. Legal transitions are enforced in the
 *  Phase 5 service-layer state machine, not here - this is just the value set. */
public enum ProjectStatus {
    FOLLOWING_UP,
    CLOSED,
    CONFIRMED,
    ACTIVE
}
