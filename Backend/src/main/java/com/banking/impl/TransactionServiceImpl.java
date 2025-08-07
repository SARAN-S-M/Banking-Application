package com.banking.impl;

import com.banking.enums.TransactionType;
import com.banking.pojo.Transaction;
import com.banking.util.Utility;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransactionServiceImpl {

    public List<Transaction> getTransactionHistory(int customerId, Long fromMillisecondDate, Long toMillisecondDate) {
        List<Transaction> transactions = new ArrayList<>();

        LocalDate fromDate = Utility.millisToLocalDate(fromMillisecondDate);
        LocalDate toDate = Utility.millisToLocalDate(toMillisecondDate);

        String sql = """
                Select
                    distinct Transaction.*,
                    fromCustomer.name AS fromCustomerName,
                    toCustomer.name AS toCustomerName
                from
                    Transaction
                left join
                    Customer AS fromCustomer
                on
                    fromCustomer.customerId = Transaction.fromCustomerId
                left join
                    Customer AS toCustomer
                on
                    toCustomer.customerId = Transaction.toCustomerId
                where
                    (Transaction.fromCustomerId = ? or Transaction.toCustomerId = ? ) and Transaction.time between ? and ?
                order by Transaction.time desc
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            pstmt.setInt(2, customerId);
            pstmt.setTimestamp(3, Timestamp.valueOf(fromDate.atStartOfDay()));
            pstmt.setTimestamp(4, Timestamp.valueOf(toDate.atTime(23, 59, 59)));

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Transaction trans = new Transaction();

                trans.setTransactionId(rs.getInt("transactionId"));
                trans.setFromCustomerId(rs.getInt("fromCustomerId"));
                trans.setToCustomerId(rs.getInt("toCustomerId"));
                trans.setAmount(rs.getInt("amount"));
                trans.setTransactionType(TransactionType.getTransactionType(rs.getInt("transactionType")));
                trans.setOperationalFee(rs.getInt("operationalFee"));
                trans.setBalance(rs.getInt("balance"));
                trans.setTime(Utility.localDateToMillis(rs.getTimestamp("time").toLocalDateTime().toLocalDate()));
                trans.setMaintenanceFee(rs.getInt("maintenanceFee"));
                trans.setFromCustomerName(rs.getString("fromCustomerName"));
                trans.setToCustomerName(rs.getString("toCustomerName"));


                transactions.add(trans);
            }
            return transactions;

        } catch (SQLException e) {
            System.out.print("Error in Fetching Transaction History Data " + e.getMessage());
            throw new RuntimeException("Error in data base connection");
        }
    }

    public int getTransactionCount(int customerId) {
        String sql = """
                select
                    count(*) as count
                from
                    transaction
                join
                    customer
                on
                    transaction.fromCustomerId = customer.customerId
                where
                    transaction.fromCustomerId = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                throw new RuntimeException("Error in getting transaction count");
            }
            return rs.getInt("count");

        }   catch (SQLException e) {
            System.out.print("Error in getting transaction count " + e.getMessage());
            throw new RuntimeException("Error in Data base connection");
        }
    }
}
