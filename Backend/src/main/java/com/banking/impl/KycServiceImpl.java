package com.banking.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class KycServiceImpl {

    public boolean checkKycStatus(int customerId) {
        String sql = """
            select
                *
            from
                Kyc
            join
                Customer
            on
                Customer.customerId = Kyc.customerId
            where
                kyc.customerId = ?
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            ResultSet rs = pstmt.executeQuery();

            return rs.next();
        }
        catch (SQLException e) {
            System.out.println("Error in checking KYC status " + e.getMessage());
            throw new RuntimeException("Error in Database Connection");
        }
    }

    public void insertKycDetails(int customerId, Long aadhaarNumber, String panNumber) {
        String sql = "insert into Kyc (customerId, aadhaarNumber, panNumber) values (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            pstmt.setLong(2, aadhaarNumber);
            pstmt.setString(3, panNumber);

            int rowInserted = pstmt.executeUpdate();

            if (rowInserted == 0) {
                throw new RuntimeException("Error in Inserting kyc details");
            }
        } catch (SQLException e) {
            System.out.println("Error in connecting to Data base " + e.getMessage());
            throw new RuntimeException("Error in Database connection");
        }
    }

    public boolean checkAadharNumberAlreadyExists(Long aadharNumber) {
        String sql = """
                 Select
                    *
                 from
                    kyc
                 join
                    customer
                 on
                    customer.customerID = Kyc.customerId
                 where
                    Kyc.aadhaarNumber = ?
                 """;

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, aadharNumber);

            ResultSet rs = pstmt.executeQuery();

            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error in connecting to Data base " + e.getMessage());
            throw new RuntimeException("Error in Database connection");
        }
    }

    public boolean checkPanNumberAlreadyExists(String panNumber) {
        String sql = """
                 Select
                    *
                 from
                    kyc
                 join
                    customer
                 on
                    customer.customerID = Kyc.customerId
                 where
                    Kyc.panNumber = ?
                 """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, panNumber);

            ResultSet rs = pstmt.executeQuery();

            return rs.next();
        } catch (SQLException e) {
            System.out.println("Error in connecting to Data base " + e.getMessage());
            throw new RuntimeException("Error in Database connection");
        }
    }
}
