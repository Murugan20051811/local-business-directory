package com.localdirectory.backend.business;

public enum BusinessStatus {
    PENDING,
    APPROVED,
    REJECTED,
    SUSPENDED;

    /** The moves an ADMIN may make. Owners reach PENDING only by creating or editing. */
    public boolean canMoveTo(BusinessStatus target) {
        return switch (this) {
            case PENDING -> target == APPROVED || target == REJECTED;
            case APPROVED -> target == SUSPENDED;
            case SUSPENDED -> target == APPROVED;
            case REJECTED -> false;
        };
    }
}