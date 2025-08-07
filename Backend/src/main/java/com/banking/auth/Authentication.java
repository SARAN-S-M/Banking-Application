package com.banking.auth;

import com.banking.api.CustomerService;
import com.banking.pojo.CustomerSummary;

import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpServletRequest;

public class Authentication {
    public static void validateUserSession(HttpServletRequest request, int requiredRoleId) {
        HttpSession session = request.getSession(false);
        if (null == session) {
            throw new RuntimeException("No session found");
        }

        Object userObj = session.getAttribute("user");
        if (null == userObj || !(userObj instanceof CustomerSummary)) {
            throw new RuntimeException("Invalid session");
        }

        CustomerSummary customer = (CustomerSummary) userObj;

        if (null == customer.getCustomerId()) {
            throw new RuntimeException("User ID missing");
        }

        if (customer.getRole() != requiredRoleId) {
            throw new RuntimeException("Unauthorized access");
        }

        CustomerService customerService = new CustomerService();
        boolean isExists = customerService.isCustomerExists(customer.getCustomerId());

        if (!isExists) {
            throw new RuntimeException("User does not exists. Unauthorized user");
        }
    }

    public static int getCustomerId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        CustomerSummary customerSummary = (CustomerSummary) session.getAttribute("user");
        return customerSummary.getCustomerId();
    }
}
