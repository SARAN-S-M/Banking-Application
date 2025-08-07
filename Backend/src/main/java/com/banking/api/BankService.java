package com.banking.api;

import com.banking.enums.AccountStatus;
import com.banking.enums.TransactionType;
import com.banking.enums.UserRole;
import com.banking.impl.BankDetailServiceImpl;
import com.banking.impl.CustomerServiceImpl;
import com.banking.pojo.CustomerSummary;
import com.banking.util.Utility;

import java.util.List;
import java.util.Set;

public class BankService {

    public int calculateOperationalFee(int amount) {
        if (amount > 5000) {
            System.out.println("Your amount is greater than 5000 so operation fee of Rs. 10 is applicable for this transaction");
            return 10; // Rs. 10 is changed as operational fee if amount greater than 5000
        }
        return 0;
    }

    public int calculateMaintenanceFee(int customerId) {
        BankDetailServiceImpl bankDetailServiceImpl = new BankDetailServiceImpl();

        int transactionCount = bankDetailServiceImpl.getTransactionCount(customerId);
        Set<CustomerSummary> topThreeCustomers = bankDetailServiceImpl.getTopThreeCustomers();

        if (transactionCount == 0 || transactionCount % 10 != 0) {
            return 0;
        }

        for (CustomerSummary customerSummary : topThreeCustomers) {
            if (customerSummary.getCustomerId() == customerId) {
                System.out.println("Although this is you tenth transaction but you are an on top three customer according to balance so no maintenance fee");
                return 0;
            }
        }
        System.out.println("This is you 10th transaction so maintenance fee is applicable for this transaction");
        return 100;
    }

    public void atmTransaction(int customerId, int amount, int tpin) {
        isAccountActive(customerId);

        tpin = Integer.parseInt(Utility.encryptTpin(String.valueOf(tpin)));

        executeTransaction(amount, customerId, tpin, 0, TransactionType.ATM.getTransactionCode());
    }

    public void cashDeposit(int customerId, int amount, int tpin) {
        isAccountActive(customerId);

        tpin = Integer.parseInt(Utility.encryptTpin(String.valueOf(tpin)));

        BankDetailServiceImpl bankDetailServiceImpl = new BankDetailServiceImpl();

        isValidAmount(amount);
        isValidTPin(customerId, tpin);

        bankDetailServiceImpl.addFund(customerId, amount);

        int balance = bankDetailServiceImpl.getAccountBalance(customerId);

        bankDetailServiceImpl.insertTransaction(0, customerId, amount, TransactionType.CASH_DEPOSIT.getTransactionCode(), 0, 0, balance);
    }

    public void accountTransfer(int customerId, int amount, int toCustomerId, int tpin) {
        isAccountActive(customerId);

        tpin = Integer.parseInt(Utility.encryptTpin(String.valueOf(tpin)));

        CustomerServiceImpl customerServiceImpl = new CustomerServiceImpl();

        boolean isExists = customerServiceImpl.isCustomerExists(toCustomerId);

        if (!isExists) {
            throw new RuntimeException("Receiver customer does not exists");
        }

        if (customerServiceImpl.getUserRole(toCustomerId) != UserRole.CUSTOMER.getRoleId()) {
            throw new RuntimeException("receiver role must be customer");
        }

        if (customerId == toCustomerId) {
            throw new RuntimeException("From and to customer ID cannot be same");
        }

        executeTransaction(amount, customerId, tpin, toCustomerId, TransactionType.ACCOUNT_TRANSFER.getTransactionCode());
    }

    public List<CustomerSummary> getCustomers(int limit, String order, String sortBy, int offset) {
        BankDetailServiceImpl bankDetailServiceImpl = new BankDetailServiceImpl();

        if (limit <= 0) {
            throw new RuntimeException("Number of Records or Limit should be greater than 0");
        }

        if (null == order || (!order.equalsIgnoreCase("ASC") && !order.equalsIgnoreCase("DESC"))) {
            throw new RuntimeException("Invalid order type");
        }

        if (null == sortBy || (!sortBy.equalsIgnoreCase("balance") && !sortBy.equalsIgnoreCase("transaction"))) {
            throw new RuntimeException("Invalid Sort by value");
        }

        if (offset < 0) {
            throw new RuntimeException("Offset Cannot be less than zero");
        }

        return bankDetailServiceImpl.getCustomer(limit, order, sortBy, offset);
    }

    public CustomerSummary getCustomerSummary(int customerId) {
        BankDetailServiceImpl bankDetailServiceImpl = new BankDetailServiceImpl();
        return bankDetailServiceImpl.getCustomerSummary(customerId);
    }

    public void isValidTPin(int customerId, int tpin) {
        BankDetailServiceImpl bankDetailServiceImpl = new BankDetailServiceImpl();
        bankDetailServiceImpl.isValidTPin(customerId, tpin);
    }

    public void isValidAmount(int amount) {
        if (amount <= 0) {
            throw new RuntimeException("Amount should be greater than 0");
        }
    }

    public void executeTransaction(int amount, int customerId, int tpin, int toCustomerId, int transactionType) {
        BankDetailServiceImpl bankDetailServiceImpl = new BankDetailServiceImpl();

        isValidAmount(amount);
        isValidTPin(customerId, tpin);

        int operationalFee = calculateOperationalFee(amount);
        int maintenanceFee = calculateMaintenanceFee(customerId);

        int newAmount = amount + operationalFee + maintenanceFee;

        int balance = bankDetailServiceImpl.getAccountBalance(customerId);
        int totalAmount = newAmount + 1000;

        if (balance < totalAmount) {
            throw new RuntimeException("You does not have enough balance. You need " + totalAmount + " to process this transaction");
        }

        bankDetailServiceImpl.deductFundsFromAccount(customerId, newAmount);

        if (transactionType == TransactionType.ACCOUNT_TRANSFER.getTransactionCode()) {
            bankDetailServiceImpl.addFund(toCustomerId, amount);
        }

        bankDetailServiceImpl.insertTransaction(
                customerId, toCustomerId, newAmount,
                transactionType,
                operationalFee, maintenanceFee, balance);

        PasswordService passwordService = new PasswordService();
        passwordService.forcePasswordChange(customerId);
    }

    public void isAccountActive(int customerId) {
        CustomerService customerService = new CustomerService();
        int accountStatus = customerService.getAccountStatus(customerId);

        if (accountStatus != AccountStatus.ACTIVE.getStatusCode()) {
            throw new RuntimeException("You account should be in active status to process transactions");
        }
    }
}
