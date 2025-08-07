package com.banking.api;

import com.banking.impl.TransactionServiceImpl;
import com.banking.pojo.Transaction;
import java.util.List;

public class TransactionService {
    public List<Transaction> viewTransactionHistory(int customerId, Long fromDate, Long toDate) {
        if (null == fromDate || null == toDate) {
            throw new RuntimeException("From or To date cannot be null");
        }

        TransactionServiceImpl transactionServiceImpl = new TransactionServiceImpl();
        return transactionServiceImpl.getTransactionHistory(customerId, fromDate, toDate);
    }
}
