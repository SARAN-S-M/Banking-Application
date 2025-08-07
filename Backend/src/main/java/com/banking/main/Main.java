//package com.banking.main;
//
//import com.banking.api.*;
//import com.banking.enums.AccountStatus;
//import com.banking.enums.UserRole;
//import com.banking.pojo.Customer;
//import com.banking.pojo.CustomerSummary;
//import com.banking.pojo.Kyc;
//import com.banking.pojo.Transaction;
//import com.banking.util.Utility;
//
//import java.time.LocalDate;
//import java.time.format.DateTimeParseException;
//import java.util.List;
//import java.util.Scanner;
//
//public class Main {
//    public static void main(String[] args) {
//        start();
//    }
//
//    // implementation functions
//
//    public static void start(){
//        boolean loop = true;
//
//        while (loop) {
//            try {
//                Scanner sc = new Scanner(System.in);
//
//                showInitialOptions();
//                try {
//                    String strOption = sc.nextLine();
//                    int option = Integer.parseInt(strOption);
//
//                    switch (option) {
//                        case 1: {
//                            addCustomer(sc);
//                            break;
//                        }
//                        case 2: {
//                            Customer customer = login(sc);
//                            if (customer == null) {
//                                break;
//                            }
//
//                            CustomerService customerService = new CustomerService();
//                            int userRole = customerService.getUserRole(customer.getCustomerId());
//
//                            if (userRole == 0) {
//                                break;
//                            }
//
//                            if (userRole == 1) {
//                                customerFlow(sc, customer);
//                            } else if (userRole == 2) {
//                                adminFlow(sc, customer);
//                            }
//                            break;
//                        }
//                        case 3: {
//                            try {
//                                String strCustomerId = sc.nextLine();
//                                int customerId = Integer.parseInt(strCustomerId);
//                                changePassword(sc, customerId);
//                            } catch (NumberFormatException e) {
//                                System.out.println("Invalid number input. Please enter numeric values where required.");
//                            } catch (Exception e) {
//                                System.out.println("Something went wrong: " + e.getMessage());
//                            }
//                        }
//                        default: {
//                            loop = false;
//                            System.out.println("\t Thank you!!!");
//                            break;
//                        }
//                    }
//                } catch (NumberFormatException e) {
//                    System.out.println("Invalid number input. Please enter numeric values where required.");
//                } catch (Exception e) {
//                    System.out.println("Something went wrong: " + e.getMessage());
//                }
//            } catch (NumberFormatException e) {
//                System.out.println("Invalid number input. Please enter numeric values where required.");
//            }
//        }
//    }
//
//    public static void showInitialOptions() {
//        System.out.println("""
//                choose any option below\s
//                1. Add new Customer\s
//                2. Login\s
//                3. Change Password\s
//                4. Exit\s
//                """);
//    }
//
//    public static void customerFlow(Scanner sc, Customer customer) {
//        boolean flag = true;
//        while (flag) {
//            try {
//                showCustomerOptions();
//                String strChoice = sc.nextLine();
//                int choice = Integer.parseInt(strChoice);
//
//                if ((choice >= 1) && (choice <= 5)) {
//                    try {
//                        BankService bankService = new BankService();
//                        int accountStatus = bankService.getAccountStatus(customer.getCustomerId());
//                        if (accountStatus != AccountStatus.CLOSED.getCode() &&
//                                accountStatus == AccountStatus.SUSPENDED.getCode()) {
//                            System.out.println("You account is in suspended status. Please change you password to activate account");
//                            continue;
//                        }
//                    } catch (Exception ex) {
//                        System.out.println("Error in getting account status " + ex.getMessage());
//                    }
//                }
//
//                switch (choice) {
//                    case 1: {
//                        verifyKyc(sc, customer);
//                        break;
//                    }
//                    case 2: {
//                        atmWithdrawal(sc, customer);
//                        BankService bankService = new BankService();
//                        int accountStatus = bankService.getAccountStatus(customer.getCustomerId());
//                        if (accountStatus != AccountStatus.CLOSED.getCode() &&
//                                accountStatus == AccountStatus.SUSPENDED.getCode()) {
//                            changePassword(sc, customer.getCustomerId());
//                        }
//                        break;
//                    }
//                    case 3: {
//                        cashDeposit(sc, customer);
//                        break;
//                    }
//                    case 4: {
//                        accountTransfer(sc, customer);
//                        BankService bankService = new BankService();
//                        int accountStatus = bankService.getAccountStatus(customer.getCustomerId());
//                        if (accountStatus != AccountStatus.CLOSED.getCode() &&
//                                accountStatus == AccountStatus.SUSPENDED.getCode()) {
//                            changePassword(sc, customer.getCustomerId());
//                        }
//                        break;
//                    }
//                    case 5: {
//                        viewTransactions(sc, customer);
//                        break;
//                    }
//                    case 6: {
//                        changePassword(sc, customer.getCustomerId());
//                        break;
//                    }
//                    case 7: {
//                        checkBalance(customer);
//                        break;
//                    }
//                    default: {
//                        flag = false;
//                        System.out.println("Logged Out");
//                        break;
//                    }
//                }
//            } catch (NumberFormatException e) {
//                System.out.println("Invalid number input. Please enter numeric values where required.");
//            } catch (Exception e) {
//                System.out.println("Something went wrong: " + e.getMessage());
//            }
//        }
//    }
//
//    public static void adminFlow(Scanner sc, Customer customer) {
//        boolean flag = true;
//        while (flag) {
//            showAdminOptions();
//
//            try {
//                String strChoice = sc.nextLine();
//                int choice = Integer.parseInt(strChoice);
//
//                switch (choice) {
//                    case 1: {
//                        viewTopNCustomer(sc, customer);
//                        break;
//                    }
//                    case 2: {
//                        deleteUser(sc);
//                        break;
//                    }
//                    default: {
//                        flag = false;
//                        System.out.println("Logged Out");
//                        break;
//                    }
//                }
//
//            } catch (NumberFormatException e) {
//                System.out.println("Invalid number input. Please enter numeric values where required.");
//            } catch (Exception e) {
//                System.out.println("Something went wrong: " + e.getMessage());
//            }
//        }
//    }
//
//    private static void deleteUser(Scanner sc) {
//        try {
//            System.out.print("Enter the customer id to delete: ");
//            String strCustomerId = sc.nextLine();
//            int customerId = Integer.parseInt(strCustomerId);
//
//            CustomerService customerService = new CustomerService();
//
//            if (!customerService.isCustomerExists(customerId)) {
//                return;
//            }
//
//            String message = customerService.deleteUser(customerId);
//
//            System.out.println(message);
//
//        } catch (NumberFormatException e) {
//            System.out.println("Error in deleting customer");
//        }
//    }
//
//    public static void addCustomer(Scanner sc) {
//        try {
//            Customer customer = new Customer();
//            System.out.print("Enter name: ");
//            customer.setName(sc.nextLine());
//
//            CustomerService customerService = new CustomerService();
//            if (!customerService.isValidName(customer.getName())) {
//                return;
//            }
//
//            System.out.print("Enter date of birth (yyyy-MM-dd): ");
//            String dobInput = Utility.normalizeDateInput(sc.nextLine());
//            Long date = Utility.localDateToMillis(LocalDate.parse(dobInput));
//            customer.setDob(date);
//
//            if (!customerService.isValidDOB(customer)) {
//                return;
//            }
//
//            System.out.print("Enter password: ");
//            String password = sc.nextLine();
//
//            if (!Utility.isPasswordValid(password)) {
//                return;
//            }
//
//            System.out.print("Re-enter password: ");
//            String confirmPassword = sc.nextLine();
//
//            if (!password.equals(confirmPassword)) {
//                System.out.println("Password do not match. Please try again");
//                return;
//            }
//
//            customer.setPassword(password);
//
//            System.out.print("Enter address: ");
//            customer.setAddress(sc.nextLine());
//
//            if (!customerService.isValidAddress(customer.getAddress())) {
//                return;
//            }
//
//            System.out.print("Enter mobile number (with optional country code): ");
//            customer.setMobileNumber(sc.nextLine());
//
//            if (!customerService.isValidMobileNumber(customer.getMobileNumber())) {
//                return;
//            }
//
//            System.out.print("create your 4 digit transaction-pin: ");
//            String strTpin = sc.nextLine();
//
//            if (!Utility.isValidTpin(strTpin)){
//                return;
//            }
//
//            System.out.print("Re-type your transaction-pin: ");
//            String strConfirmPin = sc.nextLine();
//
//            if (!strTpin.equals(strConfirmPin)){
//                System.out.println("Transaction pin and confirm pin does not match");
//                return;
//            }
//
//            int intTpin = Integer.parseInt(strTpin);
//            customer.setTpin(intTpin);
//
//            System.out.println("""
//                    choose account role
//                    1. customer
//                    2. admin
//                    """);
//            String strOption = sc.nextLine();
//            int option = Integer.parseInt(strOption);
//
//            if (option == 1) {
//                customer.setRole(UserRole.CUSTOMER.getCode());
//            } else if (option == 2) {
//                customer.setRole(UserRole.ADMIN.getCode());
//            } else {
//                System.out.println("Invalid Customer Role");
//                return;
//            }
//
//            CustomerSummary summary = customerService.addCustomer(customer);
//
//            if (summary == null) {
//                System.out.println("Customer could not be added. Validation failed or DB error.");
//                return;
//            }
//
//            System.out.println("User added successfully.");
//            System.out.println("Customer id : " + summary.getCustomerId());
//            if (customer.getRole() == 1) {
//            System.out.println("Account Number is : " + summary.getAccountNumber());
//            }
//
//        } catch (NumberFormatException e) {
//            System.out.println("Invalid number input. Please enter numeric values where required.");
//        } catch (DateTimeParseException e) {
//            System.out.println("Invalid date format. Please enter DOB in yyyy-MM-dd format.");
//        } catch (Exception e) {
//            System.out.println("Something went wrong: " + e.getMessage());
//        }
//    }
//
//    public static Customer login(Scanner sc) {
//        try {
//            Customer customer = new Customer();
//            CustomerService customerService = new CustomerService();
//
//            System.out.print("Enter you customer Id : ");
//            String strCustomerID = sc.nextLine();
//            customer.setCustomerId(Integer.parseInt(strCustomerID));
//
//            if (!customerService.isCustomerExists(customer.getCustomerId())) {
//                return null;
//            }
//
//            System.out.print("Enter you password : ");
//            customer.setPassword(sc.nextLine());
//
//            boolean success = customerService.authenticate(customer);
//
//            if (!success) {
//                System.out.println("Login Unsuccessful");
//                return null;
//            }
//
//            System.out.println("Login successful");
//
//            return customer;
//
//        } catch (NumberFormatException e) {
//            System.out.println("Invalid number input. Please enter numeric values where required.");
//        } catch (Exception e) {
//            System.out.println("Error! : " + e.getMessage());
//        }
//        return null;
//
//    }
//
//    public static void showCustomerOptions() {
//        System.out.println("""
//                Choose any one below\s
//                1. Verify KYC\s
//                2. ATM withdrawal\s
//                3. Cash Deposit\s
//                4. Account Transfer\s
//                5. View Transactions\s
//                6. Change Password\s
//                7. check account balance\s
//                8. exit""");
//    }
//
//    public static void showAdminOptions() {
//        System.out.println("""
//                1. View Top n customers based on Balance\s
//                2. Remove User
//                3. Exit
//                """);
//    }
//
//    public static void verifyKyc(Scanner sc, Customer customer) {
//        try {
//            Kyc kyc = new Kyc();
//            KycService kycService = new KycService();
//
//            if (kycService.checkKycStatus(customer.getCustomerId())) {
//                return;
//            }
//
//            System.out.print("Enter your Aadhaar Number: ");
//            String strAadhaarNumber = sc.nextLine();
//            kyc.setAadhaarNumber(Long.parseLong(strAadhaarNumber));
//
//            if (!kycService.isValidAadhaarNumber(kyc.getAadhaarNumber())) {
//                return;
//            }
//
//            System.out.print("Enter your Pan Number: ");
//            kyc.setPanNumber(sc.nextLine());
//
//            if (!kycService.isValidPanNumber(kyc.getPanNumber())) {
//                return;
//            }
//
//            String success = kycService.addKycDetails(customer.getCustomerId(), kyc);
//
//            System.out.println(success);
//
//        } catch (NumberFormatException e) {
//            System.out.println("Invalid number input. Please enter numeric values where required.");
//        } catch (Exception e) {
//            System.out.println("Something went wrong: " + e.getMessage());
//        }
//    }
//
//    public static void atmWithdrawal(Scanner sc, Customer customer) {
//        try {
//            System.out.print("Enter the amount to withdrawal :");
//            String strAmount = sc.nextLine();
//            int amount = Integer.parseInt(strAmount);
//
//            BankService bankService = new BankService();
//            if (!bankService.isValidAmount(amount)){
//                return;
//            }
//
//            System.out.print("Enter your Transaction pin: ");
//            String strTPin = sc.nextLine();
//
//            if (!Utility.isValidTpin(strTPin)){
//                return;
//            }
//
//            String encryptedTpin = Utility.encryptTpin(strTPin);
//            int intEncryptedTpin = Integer.parseInt(encryptedTpin);
//
//            String message = bankService.atmTransaction(customer.getCustomerId(), amount, intEncryptedTpin);
//
//            System.out.println(message);
//
//        } catch (NumberFormatException e) {
//            System.out.println("Invalid number input. Please enter numeric values where required.");
//        } catch (Exception e) {
//            System.out.println("Something went wrong: " + e.getMessage());
//        }
//    }
//
//    public static void cashDeposit(Scanner sc, Customer customer){
//        try {
//            System.out.print("Enter the amount to Deposit: ");
//            String strAmount = sc.nextLine();
//            int amount = Integer.parseInt(strAmount);
//
//            BankService bankService = new BankService();
//            if (!bankService.isValidAmount(amount)){
//                return;
//            }
//
//            System.out.print("Enter your Transaction pin: ");
//            String strTPin = sc.nextLine();
//
//            if (!Utility.isValidTpin(strTPin)){
//                return;
//            }
//
//            String encryptedTpin = Utility.encryptTpin(strTPin);
//            int intEncryptedTpin = Integer.parseInt(encryptedTpin);
//
//            String message = bankService.cashDeposit(customer.getCustomerId(), amount, intEncryptedTpin);
//
//            System.out.println(message);
//        } catch (NumberFormatException e) {
//            System.out.println("Invalid number input. Please enter numeric values where required.");
//        } catch (Exception e) {
//            System.out.println("Something went wrong: " + e.getMessage());
//        }
//    }
//
//    public static void accountTransfer(Scanner sc, Customer customer) {
//        try {
//            System.out.print("Enter the amount to transfer: ");
//            String strAmount = sc.nextLine();
//            int amount = Integer.parseInt(strAmount);
//
//            BankService bankService = new BankService();
//            if (!bankService.isValidAmount(amount)){
//                return;
//            }
//
//            System.out.print("Enter the receiver customer id: ");
//            String strToCustomerId = sc.nextLine();
//            int toCustomerId = Integer.parseInt(strToCustomerId);
//
//            CustomerService customerService = new CustomerService();
//            if (!customerService.isCustomerExists(toCustomerId)) {
//                return;
//            }
//
//            System.out.print("Enter your Transaction pin: ");
//            String strTPin = sc.nextLine();
//
//            if (!Utility.isValidTpin(strTPin)){
//                return;
//            }
//
//            String encryptedTpin = Utility.encryptTpin(strTPin);
//            int intEncryptedTpin = Integer.parseInt(encryptedTpin);
//
//            String message = bankService.accountTransfer(customer.getCustomerId(), amount, toCustomerId, intEncryptedTpin);
//
//            System.out.println(message);
//        } catch (NumberFormatException e) {
//            System.out.println("Invalid number input. Please enter numeric values where required.");
//        } catch (Exception e) {
//            System.out.println("Something went wrong: " + e.getMessage());
//        }
//    }
//
//    public static void viewTransactions(Scanner sc, Customer customer) {
//        try {
//            System.out.print("Enter from date (YYYY-MM-DD): ");
//            LocalDate fromLocalDate = LocalDate.parse(Utility.normalizeDateInput(sc.nextLine()));
//            Long fromDate = Utility.localDateToMillis(fromLocalDate);
//
//            System.out.print("Enter to date (YYYY-MM-DD): ");
//            LocalDate toLocalDate = LocalDate.parse(Utility.normalizeDateInput(sc.nextLine()));
//            Long toDate = Utility.localDateToMillis(toLocalDate);
//
//            System.out.println(fromDate);
//            System.out.println(toDate);
//
//            BankService bankService = new BankService();
//            CustomerSummary customerSummary = bankService.getCustomerSummary(customer.getCustomerId());
//
//            if (customerSummary != null) {
//                System.out.println("Name: " + customerSummary.getName() + "\n" +
//                        "Account Number: " + customerSummary.getAccountNumber() + "\n" +
//                        "Balance: " + customerSummary.getBalance() + "\n");
//            }
//
//            TransactionService transactionService = new TransactionService();
//            List<Transaction> transactions = transactionService.viewTransactionHistory(customer.getCustomerId(), fromDate, toDate);
//
//            if (transactions == null || transactions.isEmpty()) {
//                System.out.println("No Transaction for the given time period");
//            } else {
//                System.out.println("fromCustomerId | toCustomerId | Amount | TransactionType | OperationalFee | Balance | Time | MaintenanceFee");
//            }
//            assert transactions != null;
//            for (Transaction trans : transactions) {
//                System.out.println(trans.getFromCustomerId() + " | " +
//                        trans.getToCustomerId() + " | " +
//                        trans.getAmount() + " | " +
//                        trans.getTransactionType() + " | " +
//                        trans.getOperationalFee() + " | " +
//                        trans.getBalance() + " | " +
//                        Utility.millisToLocalDate(trans.getTime()) + " | " +
//                        trans.getMaintenanceFee()
//                );
//            }
//        } catch (DateTimeParseException e) {
//            System.out.println("Invalid date format. Please enter DOB in yyyy-MM-dd format.");
//        } catch (Exception e) {
//            System.out.println("Something went wrong: " + e.getMessage());
//        }
//    }
//
//    public static void changePassword(Scanner sc, int customerId) {
//        try {
//            System.out.print("Enter new password: ");
//            String password = sc.nextLine();
//
//            if (!Utility.isPasswordValid(password)) {
//                return;
//            }
//
//            System.out.print("Re-enter new password: ");
//            String confirmPassword = sc.nextLine();
//
//            if (!password.equals(confirmPassword)) {
//                System.out.print("Password do not match. Please try again");
//                return;
//            }
//
//            if (!Utility.isPasswordValid(password)) {
//                return;
//            }
//
//            PasswordService passwordService =  new PasswordService();
//            String message = passwordService.updateNewPassword(customerId, password);
//
//            System.out.println(message);
//
//        } catch (Exception e) {
//            System.out.println("Something went wrong: " + e.getMessage());
//        }
//    }
//
//    public static void viewTopNCustomer(Scanner sc, Customer customer) {
//        try {
//            System.out.print("Enter number of customer: ");
//            String strLimit = sc.nextLine();
//            int limit = Integer.parseInt(strLimit);
//
//            String order;
//            System.out.println("""
//                Choose any one order type:\s
//                1. Ascending order
//                2. Descending order
//                """);
//            String strOption = sc.nextLine();
//            int option = Integer.parseInt(strOption);
//
//            if (option == 1) {
//                order = "ASC";
//            } else {
//                order = "DESC";
//            }
//
//            BankService bankService = new BankService();
//            List<CustomerSummary> topNCustomers = bankService.viewTopNCustomers(customer.getCustomerId(), limit, order);
//
//            if (topNCustomers == null || topNCustomers.isEmpty()) {
//                System.out.println("No Customer Found");
//            }
//
//            System.out.println("Customer Name | Account Number | Balance");
//
//            assert topNCustomers != null;
//            for (CustomerSummary customerSummary : topNCustomers) {
//                System.out.println(customerSummary.getName() + " | " +
//                        customerSummary.getAccountNumber() + " | " +
//                        customerSummary.getBalance() + " | ");
//            }
//
//        } catch (NumberFormatException e) {
//            System.out.println("Invalid number input. Please enter numeric values where required.");
//        } catch (Exception e) {
//            System.out.println("Something went wrong: " + e.getMessage());
//        }
//    }
//
//    public static void checkBalance(Customer customer){
//        BankService bankService = new BankService();
//        CustomerSummary customerSummary = bankService.getCustomerSummary(customer.getCustomerId());
//
//        if (customerSummary != null) {
//            System.out.println("Name: " + customerSummary.getName() + "\n" +
//                    "Account Number: " + customerSummary.getAccountNumber() + "\n" +
//                    "Balance: " + customerSummary.getBalance() + "\n");
//            return;
//        }
//        System.out.println("Customer does not exists");
//    }
//}