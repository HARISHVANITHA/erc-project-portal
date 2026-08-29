package com.x10think.erc.entity;

/** Mirrors employees.role ENUM and notifications.recipient_role ENUM. */
public enum EmployeeRole {
    BUSINESS_DEVELOPMENT,
    ACCOUNTS,
    TECHNICAL,
    ADMIN // reserved per spec section 43/44 - not wired into any workflow yet
}
