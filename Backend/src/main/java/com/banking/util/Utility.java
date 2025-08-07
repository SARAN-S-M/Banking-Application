package com.banking.util;

import com.banking.pojo.RestMessage;

import java.time.Instant;
import java.util.Random;

import java.time.LocalDate;
import java.time.ZoneId;

public class Utility {

    public static String accountNumberGenerator(int customerId) {
        String customerIdPart = String.format("%04d", customerId);

        Random random = new Random();
        StringBuilder randomPart = new StringBuilder();

        for (int itr = 0; itr < 12; itr++) {
            randomPart.append(random.nextInt(10));
        }

        return customerIdPart + randomPart;
    }

    public static void isPasswordValid(String password) {

        if (null == password) {
            throw new RuntimeException("Password cannot be empty");
        }

        String regex = "^(?=(.*[A-Z]){2,})(?=(.*[a-z]){2,})(?=(.*\\d){2,}).+$";

        boolean isValid = password.matches(regex);

        if (!isValid) {
            throw new RuntimeException("Password must have at least 2 uppercase, 2 lowercase, and 2 digits");
        }
    }

    public static String encryptPassword(String password) {
        StringBuilder encrypted = new StringBuilder();

        for (char ch : password.toCharArray()) {
            if (Character.isLowerCase(ch)) {
                char rotated = (char) ((ch - 'a' + 1) % 26 + 'a');
                encrypted.append(rotated);
            } else if (Character.isUpperCase(ch)) {
                char rotated = (char) ((ch - 'A' + 1) % 26 + 'A');
                encrypted.append(rotated);
            } else if (Character.isDigit(ch)) {
                char rotated = (char) ((ch - '0' + 1) % 10 + '0');
                encrypted.append(rotated);
            } else {
                encrypted.append(ch);
            }
        }
        return encrypted.toString();
    }

    @Deprecated
    public static String normalizeDateInput(String input) {
        String[] parts = input.trim().split("-");

        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid date format. Please enter in YYYY-MM-DD format.");
        }

        String year = parts[0];
        String month = String.format("%02d", Integer.parseInt(parts[1]));
        String day = String.format("%02d", Integer.parseInt(parts[2]));

        return year + "-" + month + "-" + day;
    }


    public static void isValidTpin(String tpin) {
        String regex = "^\\d{4}$";

        boolean isValid = tpin.matches(regex);

        if (!isValid) {
            throw new RuntimeException("Transaction must be a 4 digit number");
        }
    }

    public static String encryptTpin(String tpin) {
        StringBuilder stringBuilder = new StringBuilder();

        for (char ch : tpin.toCharArray()){
            char rotated = (char) ((ch - '0' + 1) % 10 + '0');
            stringBuilder.append(rotated);
        }

        return stringBuilder.toString();
    }

    public static long localDateToMillis(LocalDate date) {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }

    public static LocalDate millisToLocalDate(long millis) {
        return Instant.ofEpochMilli(millis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate();
    }

    public static RestMessage createRestMessage(String message) {
        RestMessage restMessage = new RestMessage();
        restMessage.setMessage(message);
        return restMessage;
    }
}
