package com.banking.api;

import com.banking.enums.AccountStatus;
import com.banking.enums.UserRole;
import com.banking.impl.BankDetailServiceImpl;
import com.banking.impl.CustomerServiceImpl;
import com.banking.pojo.Customer;

import java.time.LocalDate;
import java.time.Period;

import com.banking.pojo.CustomerSummary;
import com.banking.util.Utility;

public class CustomerService {
    public CustomerSummary addCustomer(Customer customer) throws RuntimeException {
        CustomerServiceImpl customerServiceImpl = new CustomerServiceImpl();

        validateCustomer(customer);

        if (isMobileNumberAlreadyExists(customer.getMobileNumber())) {
            throw new RuntimeException("Mobile number already associated with another account");
        }

        String encryptedPassword = Utility.encryptPassword(customer.getPassword());
        customer.setPassword(encryptedPassword);

        String encryptedTpin = Utility.encryptTpin(String.valueOf(customer.getTpin()));
        customer.setTpin(Integer.parseInt(encryptedTpin));

        return customerServiceImpl.insertCustomer(customer);
    }

    public void authenticateUser(Customer customer) {
        CustomerServiceImpl customerServiceImpl = new CustomerServiceImpl();
        int status = getAccountStatus(customer.getCustomerId());

        if (status == AccountStatus.CLOSED.getStatusCode()) {
            throw new RuntimeException("Invalid Customer Id. You are trying to access closed account");
        }

        Utility.isPasswordValid(customer.getPassword());

        String encryptedPassword = Utility.encryptPassword(customer.getPassword());

        customerServiceImpl.isValidCustomer(customer.getCustomerId(), encryptedPassword);
    }

    public int getAccountStatus(int customerId) {
        CustomerServiceImpl customerServiceImpl = new CustomerServiceImpl();
        return customerServiceImpl.getAccountStatus(customerId);
    }

    public void updateAccountStatus(int customerId, int code) {
        CustomerServiceImpl customerServiceImpl = new CustomerServiceImpl();
        customerServiceImpl.updateAccountStatus(customerId, code);
    }

    public int getUserRole(int customerId) {
        CustomerServiceImpl customerServiceImpl = new CustomerServiceImpl();
        return customerServiceImpl.getUserRole(customerId);
    }

    public void deleteUser(int customerId) {
        CustomerServiceImpl customerServiceImpl = new CustomerServiceImpl();
        // customer exists or not also handled in this method
        int status = customerServiceImpl.getAccountStatus(customerId);

        if (status == AccountStatus.CLOSED.getStatusCode()) {
            throw new RuntimeException("Account already closed");
        }

        customerServiceImpl.updateAccountStatus(customerId, AccountStatus.CLOSED.getStatusCode());
    }

    public boolean isMobileNumberAlreadyExists(String mobileNumber) {
        CustomerServiceImpl customerService = new CustomerServiceImpl();
        return customerService.isMobileNumberAlreadyExists(mobileNumber);
    }

    // helping functions

    public void isValidName(String name) {
        if (null == name || name.trim().isEmpty()) {
            throw new RuntimeException("Customer name cannot be empty or null");
        }
    }

    public void isValidDOB(Customer customer) {
        if (null == customer.getDob()) {
            throw new RuntimeException("Date of Birth cannot be empty");
        }

        LocalDate dob = Utility.millisToLocalDate(customer.getDob());
        LocalDate today = LocalDate.now();
        Period agePeriod = Period.between(dob, today);
        customer.setAge(agePeriod.getYears());
        if (agePeriod.getYears() < 18) {
            throw new RuntimeException("Customer must be at least 18 years old");
        }
    }


    public void isValidAddress(String address) {
        if (null == address || address.trim().isEmpty()) {
            throw new RuntimeException("Address cannot be empty or null");
        }
    }

    public void isValidMobileNumber(String mobileNumber) {
        if (null == mobileNumber || !mobileNumber.matches("^(\\+\\d{1,4})?\\d{10,14}$")) {
            throw new RuntimeException("Mobile number must be valid with optional country code (e.g., +911234567890)");
        }
    }

    public boolean isCustomerExists(int customerId){
        CustomerServiceImpl customerServiceTmpl = new CustomerServiceImpl();
        return customerServiceTmpl.isCustomerExists(customerId);
    }

    public void isValidUserRole(int role) {
        UserRole.getUserRole(role);
    }

    private void validateCustomer(Customer customer) {
        isValidName(customer.getName());
        isValidDOB(customer);
        Utility.isPasswordValid(customer.getPassword());
        isValidAddress(customer.getAddress());
        isValidMobileNumber(customer.getMobileNumber());
        Utility.isValidTpin(String.valueOf(customer.getTpin()));
        isValidUserRole(customer.getRole());
    }
}
