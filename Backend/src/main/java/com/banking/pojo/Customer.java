package com.banking.pojo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Customer {
    private int customerId;
    private String name;
    private Long dob;
    private String password;
    private String address;
    private String mobileNumber;
    private int age;
    private int role;
    private int tpin;
}
