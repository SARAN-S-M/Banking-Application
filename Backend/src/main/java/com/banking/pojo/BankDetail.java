package com.banking.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BankDetail {
    private int bankDetailId;
    private int customerId;
    private long accountNumber;
    private int branchId;
    private int accountStatus;
    private int balance;
    private int accountType;
    private int tPin;
}
