package com.banking.pojo;

import com.banking.enums.AccountStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerSummary {
    private Integer customerId;
    private String name;
    private Long accountNumber;
    private Integer balance;
    private Integer role;
    private AccountStatus status;
}
