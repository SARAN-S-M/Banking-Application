package com.banking.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PasswordServiceImpl {
    public void checkSameAsOldPassword(int customerId, String encryptedPassword) {
        String sql = """
                select
                    *
                from
                    passwordHistory
                join
                    customer
                on
                    passwordHistory.customerId = customer.customerId
                where
                    passwordHistory.customerId = ? and passwordHistory.password = ?""";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            pstmt.setString(2, encryptedPassword);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                throw new RuntimeException("same as old password. Password should not be same as last 3 passwords");
            }
        } catch (SQLException e) {
            System.out.print("Error in checking password history " + e.getMessage());
            throw new RuntimeException("Error in data base connection");
        }
    }

    public int countPasswordHistory(int customerId) {
        String sql = """
                SELECT COUNT(*) as count
                FROM PasswordHistory
                WHERE customerId = ?;
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);

            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            if (rs.next()) {
                count = rs.getInt("count");
            }
            return count;
        } catch (SQLException e) {
            System.out.print("Error in counting password history " + e.getMessage());
            throw new RuntimeException("Error in counting password history");
        }
    }

    public boolean updatePasswordHistory(int customerId, String encryptedPassword) {
        String sql = """
                UPDATE PasswordHistory
                SET password = ?, updated_at = CURRENT_TIMESTAMP
                WHERE passwordHistoryId = (
                    SELECT passwordHistoryId
                    FROM (
                        SELECT passwordHistoryId
                        FROM PasswordHistory
                        WHERE customerId = ?
                        ORDER BY updated_at ASC
                        LIMIT 1
                    ) AS oldest
                );
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, encryptedPassword);
            pstmt.setInt(2, customerId);

            int rowUpdated = pstmt.executeUpdate();
            // move the new password to the first
            return rowUpdated > 0 && updateNewPassword(customerId, encryptedPassword);

        }   catch (SQLException e) {
            System.out.print("Error in updating password history " + e.getMessage());
            return false;
        }
    }

    public boolean insertPasswordHistory(int customerId, String encryptedPassword) {
        String sql = "insert into PasswordHistory (customerId, password) values (?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            pstmt.setString(2, encryptedPassword);

            int rowInserted = pstmt.executeUpdate();

            return rowInserted > 0 && updateNewPassword(customerId, encryptedPassword);

        }   catch (SQLException e) {
            System.out.print("Error in inserting password history " + e.getMessage());
            return false;
        }
    }

    public boolean updateNewPassword(int customerId, String encryptedPassword) {
        String sql = "update Customer set password = ? where customerId = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, encryptedPassword);
            pstmt.setInt(2, customerId);

            int rowUpdated = pstmt.executeUpdate();

            return rowUpdated > 0;

        }   catch (SQLException e) {
            System.out.print("Error in updating new password in customers" + e.getMessage());
            return false;
        }
    }
}

