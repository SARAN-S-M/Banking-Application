package com.banking.enums;

import lombok.Getter;

@Getter
public enum TransactionType {
    ATM(1),
    CASH_DEPOSIT(2),
    ACCOUNT_TRANSFER(3);

    private final int transactionCode;

    TransactionType(int transactionCode){
        this.transactionCode = transactionCode;
    }

    public static TransactionType getTransactionType(int transactionCode){
        for (TransactionType type: TransactionType.values()){
            if (type.getTransactionCode() == transactionCode) {
                return type;
            }
        }
        throw new IllegalArgumentException("Invalid Transaction code: " + transactionCode);
    }
}
