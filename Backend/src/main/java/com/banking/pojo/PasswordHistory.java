package com.banking.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.sql.Timestamp;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PasswordHistory {
    private Integer passwordHistoryId;
    private Integer customerId;
    private String password;
    private Timestamp createdAt;
    private Timestamp updatedAt;
}
