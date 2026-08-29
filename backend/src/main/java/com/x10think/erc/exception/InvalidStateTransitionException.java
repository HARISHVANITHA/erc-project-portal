package com.x10think.erc.exception;

/**
 * Thrown by the service-layer state machine (spec section 46) when a status
 * change is not a legal transition, e.g. COMPLETE -> FOLLOWING_UP.
 * Mapped to 409 Conflict.
 */
public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
