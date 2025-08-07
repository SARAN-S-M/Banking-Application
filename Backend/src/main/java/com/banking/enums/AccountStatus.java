package com.banking.enums;

import lombok.Getter;

@Getter
public enum AccountStatus {
    ACTIVE(1),
    INACTIVE(0),
    SUSPENDED(2),
    CLOSED(3);

    private final int statusCode;

    AccountStatus(int statusCode) {
        this.statusCode = statusCode;
    }

    public static AccountStatus getAccountStatus(int statusCode) {
        for (AccountStatus status : AccountStatus.values()) {
            if (status.getStatusCode() == statusCode) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid account status code: " + statusCode);
    }
}

