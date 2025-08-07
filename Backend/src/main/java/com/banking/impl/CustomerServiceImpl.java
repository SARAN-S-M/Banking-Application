package com.banking.impl;

import com.banking.enums.AccountStatus;
import com.banking.pojo.Customer;
import com.banking.pojo.CustomerSummary;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerServiceImpl {

    public CustomerSummary insertCustomer(Customer customer) {
        CustomerSummary customerSummary = new CustomerSummary();

        String sql = "INSERT INTO customer (name, dob, password, address, mobileNumber, age, role, accountStatus) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                int accountStatus = AccountStatus.ACTIVE.getStatusCode();

                pstmt.setString(1, customer.getName());
                pstmt.setLong(2, customer.getDob());
                pstmt.setString(3, customer.getPassword());
                pstmt.setString(4, customer.getAddress());
                pstmt.setString(5, customer.getMobileNumber());
                pstmt.setInt(6, customer.getAge());
                pstmt.setInt(7, customer.getRole());
                pstmt.setInt(8, accountStatus);

                int rowsInserted = pstmt.executeUpdate();

                int customerId = -1;
                if (rowsInserted == 0) {
                    conn.rollback();
                    System.out.println("Rolling back due to customer insert failure");
                    throw new RuntimeException("Error in inserting customer");
                }
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (!generatedKeys.next()) {
                    conn.rollback();
                    System.out.println("No customer id generated rolling back");
                    throw new RuntimeException("Error in generating customer id");
                }

                customerId = generatedKeys.getInt(1);
                customerSummary.setCustomerId(customerId);
                customerSummary.setName(customer.getName());

                if (customer.getRole() == 2) {
                    conn.commit();
                    return customerSummary;
                }

                BankDetailServiceImpl bankDetailServiceImpl = new BankDetailServiceImpl();
                customerSummary = bankDetailServiceImpl.generateBankDetail(conn, customerSummary, customer.getTpin());

                if (null == customerSummary || customerSummary.getAccountNumber() == 0 ) {
                    conn.rollback();
                    System.out.println("Rolling back due to bank detail insert failure");
                    throw new RuntimeException("Error in Adding Bank Details");
                }
                conn.commit();
                return customerSummary;
            }
            catch (SQLException e) {
                conn.rollback();
                System.out.println("Error in Adding customer: " + e.getMessage());
                throw new RuntimeException("Error in creating customer");
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            throw new RuntimeException("Error in Data base connection");
        }
    }

    public void isValidCustomer(int customerId, String encryptedPassword) {

        String sql = "select * from Customer where customerId = ?";

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                throw new RuntimeException("Customer id does not exists");
            }

            if (!rs.getString("password").equals(encryptedPassword)) {
                throw new RuntimeException("Incorrect Password");
            }
        } catch (SQLException e) {
            System.out.println("connection Error: " + e.getMessage());
            throw new RuntimeException("Error in DB connection");
        }
    }

    public int getUserRole(int customerId) {
        String sql = "select role from Customer where customerId = ?";

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                throw new RuntimeException("User does not exists");
            }
            return rs.getInt("role");

        } catch (SQLException e) {
            System.out.print("Data Base Connection Failed: " + e.getMessage());
            throw new RuntimeException("Data Base Connection Failed");
        }

    }

    public boolean isCustomerExists(int toCustomerId) {
        String sql = "select * from Customer where customerId = ? and accountStatus != ?";

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, toCustomerId);
            pstmt.setInt(2, AccountStatus.CLOSED.getStatusCode());

            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.out.print("Data Base Connection Failed: " + e.getMessage());
            throw new RuntimeException("Error in database connection");
        }
    }

    public boolean isMobileNumberAlreadyExists(String mobileNumber) {
        String sql = "select * from Customer where mobileNumber = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)){

            pstmt.setString(1, mobileNumber);

            ResultSet rs = pstmt.executeQuery();

            return rs.next();

        } catch (SQLException e) {
            System.out.println("Error in checking mobile number user: " + e.getMessage());
            throw new RuntimeException("Error in checking mobile number");
        }
    }

    public int getAccountStatus(int customerId) {
        String sql = """
                select
                    accountStatus
                from
                    Customer
                where
                    customerId = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                throw new RuntimeException("Customer does not exists");
            }

            return rs.getInt("accountStatus");

        } catch (SQLException e) {
            System.out.println("Error in checking account status " + e.getMessage());
        }
        throw new RuntimeException("Customer does not exists");
    }

    public void updateAccountStatus(int customerId, int code) {
        String sql = """
                update
                    Customer
                set
                    accountStatus = ?
                where
                    customerId = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, code);
            pstmt.setInt(2, customerId);

            int rowUpdated = pstmt.executeUpdate();

            if (rowUpdated == 0) {
                throw new RuntimeException("Error in updating account status");
            }

        }   catch (SQLException e) {
            System.out.print("Error in updating account status" + e.getMessage());
            throw new RuntimeException("Error in Database connection");
        }
    }
}
