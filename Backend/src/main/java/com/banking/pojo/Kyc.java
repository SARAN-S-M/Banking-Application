package com.banking.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Kyc {
    private Integer kycId;
    private Integer customerId;
    private Long aadhaarNumber;
    private String panNumber;
    private Boolean status;
}
