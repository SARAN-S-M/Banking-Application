package com.banking.thread;


import com.banking.impl.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

class SqlTesting {

    public void sqlService(int customerId, int amount) {

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            System.out.println("Thread " + Thread.currentThread().getName() + " entered");

            int balance = selectAndLockRow(conn, customerId);

            System.out.println("Thread " + Thread.currentThread().getName() + " implemented lock");

            Thread.sleep(5000);

            System.out.println("Thread " + Thread.currentThread().getName() + " after sleep");

            boolean isSuccessful = updateBalance(conn, customerId, amount, balance);

            if (!isSuccessful) {
                conn.rollback();
                System.out.println("Rolling back due to error");
                return;
            }

            conn.commit();
            System.out.println("Thread " + Thread.currentThread().getName() + " Updated Balance");

        } catch (RuntimeException rx) {
            System.out.println("Error! " + rx.getMessage());
        } catch (InterruptedException ix) {
            System.out.println("Interuppted exception " + ix.getMessage());
        } catch (SQLException ex) {
            System.out.println("Error in DB connection " + ex.getMessage());
        }
    }

    public int selectAndLockRow(Connection conn, int customerId) {
        String sql = """
                select
                    bankdetail.balance
                from
                    bankdetail
                join
                    customer
                on
                    bankdetail.customerId = customer.customerId
                where
                    bankdetail.customerId = ?
                for update
                """;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, customerId);
            ResultSet rs = pstmt.executeQuery();

            if (!rs.next()) {
                conn.rollback();
                throw new RuntimeException("Customer not found");
            }

            return rs.getInt("balance");

        } catch (SQLException ex) {
            throw new RuntimeException("Error in DB connection");
        }
    }

    public boolean updateBalance(Connection conn, int customerId, int amount, int balance) {
        System.out.println("Balance = " + balance);
        String sql = """
            update
                BankDetail
            set
                balance = (? + ?)
            where customerId = ?
            """;

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, balance);
            pstmt.setInt(2, amount);
            pstmt.setInt(3, customerId);

            int rowUpdates = pstmt.executeUpdate();

            if (rowUpdates == 0) {
                conn.rollback();
                throw new RuntimeException("Error in updating balance");
            }

            return true;

        } catch (SQLException e) {
            System.out.println("Error in data base connection " + e.getMessage());
            throw new RuntimeException("Error in data base connection");
        }
    }

}

class UpdateBalance implements Runnable{
    private final SqlTesting sqlTesting;

    UpdateBalance(SqlTesting sqlTesting) {
        this.sqlTesting = sqlTesting;
    }

    @Override
    public void run() {
        sqlTesting.sqlService(1, 1000);
    }
}

class DeductBalance implements Runnable {

    private final SqlTesting sqlTesting;

    DeductBalance(SqlTesting sqlTesting) {
        this.sqlTesting = sqlTesting;
    }

    @Override
    public void run() {
        sqlTesting.sqlService(1, -2000);
    }
}

public class TestThread extends Thread {
    public static void main(String[] args) {
        SqlTesting sqlTesting = new SqlTesting();

        Thread t1 = new Thread(new UpdateBalance(sqlTesting));
        Thread t2 = new Thread(new DeductBalance(sqlTesting));

        t1.start();
        t2.start();

        System.out.println("Finished..!");
    }

}






//int counter = 0;
//
//@Override
//public void run() {
//    counter++;
//
//    System.out.println("Current thread " + currentThread().getName() + " " + counter);
//}
//
//public static void main(String[] args) {
//    Thread t1 = new TestThread();
//    Thread t2 = new TestThread();
//
//    t1.start();
//    t2.start();
//
//    System.out.println("Finished..!");
//}
