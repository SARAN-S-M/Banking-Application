package com.banking.api;

import com.banking.enums.AccountStatus;
import com.banking.enums.UserRole;
import com.banking.impl.PasswordServiceImpl;
import com.banking.impl.TransactionServiceImpl;
import com.banking.util.Utility;

public class PasswordService {
    public void updateNewPassword(int customerId, String password) {

        Utility.isPasswordValid(password);

        String encryptedPassword = Utility.encryptPassword(password);

        PasswordServiceImpl passwordServiceImpl = new PasswordServiceImpl();

        passwordServiceImpl.checkSameAsOldPassword(customerId, encryptedPassword);

        CustomerService customerService = new CustomerService();

        if (customerService.getUserRole(customerId) == UserRole.CUSTOMER.getRoleId()) {
            int accountStatus = customerService.getAccountStatus(customerId);
            if (accountStatus == AccountStatus.CLOSED.getStatusCode()) {
                throw new RuntimeException("You account is closed");
            }

            if (accountStatus == AccountStatus.SUSPENDED.getStatusCode()) {
                customerService.updateAccountStatus(customerId, AccountStatus.ACTIVE.getStatusCode());
            }
        }

        int countPasswordHistory = passwordServiceImpl.countPasswordHistory(customerId);

        if (countPasswordHistory <= 2) {
            passwordServiceImpl.insertPasswordHistory(customerId, encryptedPassword);
        } else {
            passwordServiceImpl.updatePasswordHistory(customerId, encryptedPassword);
        }
    }

    public void forcePasswordChange(int customerId) {
        TransactionServiceImpl transactionServiceImpl = new TransactionServiceImpl();
        CustomerService customerService = new CustomerService();

        int transactionCount = transactionServiceImpl.getTransactionCount(customerId);

        if (transactionCount % 5 != 0) {
            return;
        }

        customerService.updateAccountStatus(customerId, AccountStatus.SUSPENDED.getStatusCode());

        System.out.println("Note: Your account has been suspended after 5 transactions. Please change your password to reactivate.");
    }
}
