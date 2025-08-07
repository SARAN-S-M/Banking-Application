package com.banking.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionRequest {
    private int customerId;
    private int toCustomerId;
    private int amount;
    private int Tpin;
}

