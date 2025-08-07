package com.banking.pojo;

import com.banking.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Transaction {
    private int transactionId;
    private Integer fromCustomerId;
    private String fromCustomerName;
    private Integer toCustomerId;
    private String toCustomerName;
    private int amount;
    private String status;
    private TransactionType transactionType;
    private int operationalFee;
    private int balance;
    private Long time;
    private int maintenanceFee;
}
