package com.banking.impl;

import com.banking.pojo.CustomerSummary;
import com.banking.util.Utility;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.banking.enums.AccountStatus;

public class BankDetailServiceImpl {

    public CustomerSummary generateBankDetail(Connection conn, CustomerSummary summary, int tpin) {

        String insertBankDetailSql = "insert into BankDetail(customerId, accountNumber, branchId, accountType, tpin)  values (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(insertBankDetailSql)) {

            long accountNumber = Long.parseLong(Utility.accountNumberGenerator(summary.getCustomerId()));

            int branchId = 1;
            int accountType = 1;

            pstmt.setInt(1, summary.getCustomerId());
            pstmt.setLong(2, accountNumber);
            pstmt.setInt(3, branchId);
            pstmt.setInt(4, accountType);
            pstmt.setInt(5, tpin);

            int rowsInserted = pstmt.executeUpdate();
            if (rowsInserted == 0) {
                System.out.println("Error in inserting bank details rolling back");
                throw new RuntimeException("Error in inserting Bank Details");
            }
            summary.setAccountNumber(accountNumber);
            summary.setBalance(10000);
            return summary;

        } catch (SQLException e) {
            System.out.println("Error inserting customer bank details " + e.getMessage());
            throw new RuntimeException("Error in inserting customer Bank Details");
        }
    }

    public void deductFundsFromAccount(int customerId, int amount) {
        String sql = """
                update
                    BankDetail
                set balance = (
                    select
                        balance - ?
                    from
                        (select
                            balance
                        from
                            BankDetail
                        join
                            customer
                        on
                            customer.customerId = BankDetail.customerId
                        where
                            BankDetail.customerId = ?) as temp )
                where
                    customerId = ?""";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, amount);
            pstmt.setInt(2, customerId);
            pstmt.setInt(3, customerId);

            int rowUpdates = pstmt.executeUpdate();

            if (rowUpdates == 0) {
                throw new RuntimeException("Error in updating account balance");
            }
        }
        catch (SQLException e) {
            System.out.println("Error in Fund deduction for Atm Withdrawal Transaction " + e.getMessage());
            throw new RuntimeException("Error in database connection");
        }
    }

    public int getTransactionCount(int customerId) {
        String transactionCountSql = """
                select
                    count(*) as transaction_count
                from
                    Transaction
                join
                    Customer
                on
                    Customer.customerId = Transaction.fromCustomerId
                where
                    Transaction.fromCustomerId = ?""";

        try (Connection conn = DBConnection.getConnection();
             // one connection = one query
             PreparedStatement countTransactionPstmt = conn.prepareStatement(transactionCountSql)) {

             countTransactionPstmt.setInt(1, customerId);

             ResultSet rs = countTransactionPstmt.executeQuery();

             int transactionCount = 0;
             if (!rs.next()) {
                 throw new RuntimeException("Error in fetching transaction count");
             }
             transactionCount = rs.getInt("transaction_count");

             return transactionCount;
        }
        catch (SQLException e) {
            System.out.println("Error in DB connection: " + e.getMessage());
            throw new RuntimeException("Error in DB connections");
        }
    }

    public Set<CustomerSummary> getTopThreeCustomers() {
        String topThreeCustomerSql = """
                select
                    BankDetail.customerId
                from
                    BankDetail
                join
                    Customer
                on
                    Customer.customerId = BankDetail.CustomerId
                order by balance DESC
                LIMIT 3
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement topThreePstmt = conn.prepareStatement(topThreeCustomerSql)) {

             ResultSet topThreeCustomer = topThreePstmt.executeQuery();
             Set<CustomerSummary> topThreeCustomerIdSet = new HashSet<>();

             while (topThreeCustomer.next()) {
                 CustomerSummary customerSummary = new CustomerSummary();
                 customerSummary.setCustomerId(topThreeCustomer.getInt("customerId"));
                 topThreeCustomerIdSet.add(customerSummary);
             }

             return topThreeCustomerIdSet;
        }
        catch (SQLException e) {
            System.out.println("Error in DB connection: " + e.getMessage());
            return null;
        }
    }

    public void insertTransaction(int fromCustomerId, int toCustomerId, int amount, int transactionType, int operationalFee, int maintenanceFee, int balance) {
        String sql = "insert into transaction (fromCustomerId, toCustomerId, amount, transactionType, operationalFee, maintenanceFee, balance) values (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, fromCustomerId);
            pstmt.setInt(2, toCustomerId);
            pstmt.setInt(3, amount);
            pstmt.setInt(4, transactionType);
            pstmt.setInt(5, operationalFee);
            pstmt.setInt(6, maintenanceFee);
            pstmt.setInt(7, balance);

            int rowInserted = pstmt.executeUpdate();

            if (rowInserted == 0) {
                throw new RuntimeException("Error in inserting transaction");
            }
        }
        catch (SQLException e) {
            System.out.println("Error in inserting  Transaction " + e.getMessage());
            throw new RuntimeException("Error in Data base connection");
        }
    }

    public int getAccountBalance(int customerId) {
        String sql = """
            Select
                BankDetail.balance
            from
                BankDetail
            join
                Customer
            on
                BankDetail.customerId = Customer.customerId
            where
                BankDetail.customerId = ?
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                throw new RuntimeException("Customer not found");
            }
            return rs.getInt("balance");
        } catch (SQLException e) {
            System.out.println("Error in getting account balance " + e.getMessage());
            throw new RuntimeException("Error in Data base connection");
        }


    }

    public void addFund(int customerId, int amount) {
        String sql = """
            update
                BankDetail
            set
                balance = (
                    select
                        temp.balance + ?
                    from (
                        select
                            BankDetail.balance
                        from
                            BankDetail
                        join
                            Customer
                        on
                            Customer.customerId = BankDetail.customerId
                        where
                            BankDetail.customerId = ?
                        ) as temp
                    )
            where customerId = ?
            """;

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, amount);
            pstmt.setInt(2, customerId);
            pstmt.setInt(3, customerId);

            int rowUpdates = pstmt.executeUpdate();

            if (rowUpdates == 0) {
                throw new RuntimeException("Error in updating balance from sender account");
            }



        } catch (SQLException e) {
            System.out.println("Error in adding fund to account " + e.getMessage());
            throw new RuntimeException("Error in data base connection");
        }
    }

    public List<CustomerSummary> getCustomer(int limit, String order, String sortBy, int offset) {
        List<CustomerSummary> customers = new ArrayList<>();

        String sql = """
                select
                    c.name,
                    b.accountNumber,
                    b.balance,
                    count(t.transactionId) as transactionCount
                from
                    Customer c
                join
                    BankDetail b
                on
                    c.customerId = b.customerId
                left join
                    Transaction t
                on
                    t.fromCustomerId = c.customerId or t.toCustomerId = c.customerId
                group by
                    c.customerId, c.name, b.accountNumber, b.balance
                order by
                    case when ? = "balance" then b.balance
                         when ? = "transaction" then count(t.transactionId)
                         else null end
                    %s
                limit ?
                offset ?
                """;

        sql = String.format(sql, order.toLowerCase());

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sortBy.toLowerCase());
            pstmt.setString(2, sortBy.toLowerCase());
            pstmt.setInt(3, limit);
            pstmt.setInt(4, offset);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                CustomerSummary customerSummary = new CustomerSummary();
                customerSummary.setName(rs.getString("name"));
                customerSummary.setAccountNumber(rs.getLong("accountNumber"));
                customerSummary.setBalance(rs.getInt("balance"));

                customers.add(customerSummary);
            }

            return customers;

        } catch (SQLException e) {
            throw new RuntimeException("Error in Fetching customers");
        }
    }

    public CustomerSummary getCustomerSummary(int customerId) {
        CustomerSummary customerSummary = new CustomerSummary();

        String sql = """
                select
                    Customer.name, BankDetail.accountNumber, BankDetail.balance
                from
                    BankDetail
                join
                    Customer
                on
                    Customer.customerId = BankDetail.customerId
                where
                    BankDetail.customerId = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                System.out.println("No customer found");
                throw new RuntimeException("No customer found");
            }

            customerSummary.setName(rs.getString("name"));
            customerSummary.setAccountNumber(rs.getLong("accountNumber"));
            customerSummary.setBalance(rs.getInt("balance"));
            return customerSummary;

        } catch (SQLException e) {
            System.out.print("Error in Fetching customer summary details " + e.getMessage());
            throw new RuntimeException("Error in Fetching customer summary details");
        }
    }

    public void isValidTPin(int customerId, int tpin) {
        String sql = """
                Select
                    *
                from
                    BankDetail
                join
                    customer
                on
                    customer.customerId = BankDetail.customerId
                where
                    BankDetail.customerId = ? and tpin = ?
                """;

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            pstmt.setInt(2, tpin);

            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                throw new RuntimeException("You have entered wrong tpin");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error in Data base connection");
        }
    }
}
