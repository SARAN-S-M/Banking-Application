package com.banking.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Branch {
    private int branchId;
    private String branchName;
    private String ifscCode;
    private String location;
}
