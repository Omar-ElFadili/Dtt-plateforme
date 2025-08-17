package com.product.dttProcuct.enums;

public enum CommandStatus {
    PENDING,
    PROCESSING,
    COMPLETED,
    CANCELLED;

    public static CommandStatus fromString(String status) {
        try {
            return CommandStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            return PENDING; // Default to PENDING if the status is invalid
        }
    }
}