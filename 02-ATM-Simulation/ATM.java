
import java.sql.*;
import java.util.Scanner;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class ATM {

    static final String URL = "jdbc:mysql://localhost:3306/atm_management";
    static final String USER = "root";
    static final String PASSWORD = "YOUR-SQL-PASSWORD";

    static Scanner sc = new Scanner(System.in);

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static String hashPIN(String pin) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] hash = md.digest(pin.getBytes(StandardCharsets.UTF_8));

        StringBuilder result = new StringBuilder();

        for (byte b : hash) {
            result.append(String.format("%02x", b & 0xff));
        }

        return result.toString();
    }

    public static String getPIN() {
        while (true) {
            System.out.print("Enter 4-digit PIN: ");
            String pin = sc.nextLine();

            if (pin.matches("[0-9]{4}")) {
                return pin;
            }

            System.out.println("Invalid PIN! Enter exactly 4 digits.");
        }
    }

    public static BigDecimal getAmount() {
        while (true) {
            System.out.print("Enter Amount: ");
            String input = sc.nextLine();

            try {
                BigDecimal amount = new BigDecimal(input);

                if (amount.compareTo(BigDecimal.ZERO) > 0
                        && amount.scale() <= 2
                        && amount.precision() <= 12) {
                    return amount;
                }

                System.out.println("Enter a positive amount with maximum 2 decimal places.");

            } catch (NumberFormatException e) {
                System.out.println("Invalid amount! Enter a valid number.");
            }
        }
    }

    public static void createAccount() {
        try (Connection con = connect()) {

            System.out.println("\n========== CREATE ACCOUNT ==========");

            System.out.print("Enter Account Holder Name: ");
            String name = sc.nextLine().trim();

            if (name.isEmpty()) {
                System.out.println("Name cannot be empty!");
                return;
            }

            String pin = getPIN();
            String pinHash = hashPIN(pin);

            String query = "INSERT INTO accounts (holder_name, pin_hash, balance) VALUES (?, ?, 0.00)";

            try (PreparedStatement ps = con.prepareStatement(
                    query, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, name);
                ps.setString(2, pinHash);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        System.out.println("\nAccount created successfully!");
                        System.out.println("Your Account Number: " + rs.getInt(1));
                        System.out.println("Remember your account number and PIN.");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static int login() {
        try (Connection con = connect()) {

            System.out.println("\n========== ATM LOGIN ==========");

            System.out.print("Enter Account Number: ");
            int accountNo;

            try {
                accountNo = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Invalid account number!");
                return -1;
            }

            String pin = getPIN();
            String pinHash = hashPIN(pin);

            String query = "SELECT account_no, holder_name FROM accounts WHERE account_no=? AND pin_hash=?";

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, accountNo);
                ps.setString(2, pinHash);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        System.out.println("\nLogin successful!");
                        System.out.println("Welcome, " + rs.getString("holder_name"));
                        return rs.getInt("account_no");
                    } else {
                        System.out.println("Invalid account number or PIN!");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        return -1;
    }

    public static void checkBalance(int accountNo) {
        String query = "SELECT balance FROM accounts WHERE account_no=?";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, accountNo);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\n========== ACCOUNT BALANCE ==========");
                    System.out.println("Available Balance: Rs. " + rs.getBigDecimal("balance"));
                } else {
                    System.out.println("Account not found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void deposit(int accountNo) {

        BigDecimal amount = getAmount();

        String update = "UPDATE accounts SET balance = balance + ? WHERE account_no = ?";

        String insert = "INSERT INTO transactions (account_no, transaction_type, amount) VALUES (?, 'DEPOSIT', ?)";

        try (Connection con = connect()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(update)) {
                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, accountNo);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("Account not found!");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(insert)) {
                    ps.setInt(1, accountNo);
                    ps.setBigDecimal(2, amount);
                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("\nDeposit successful!");
                System.out.println("Deposited Amount: Rs. " + amount);

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            System.out.println("Deposit failed: " + e.getMessage());
        }
    }

    public static void withdraw(int accountNo) {

        BigDecimal amount = getAmount();

        try (Connection con = connect()) {

            con.setAutoCommit(false);

            try {
                BigDecimal balance;

                String check = "SELECT balance FROM accounts WHERE account_no=? FOR UPDATE";

                try (PreparedStatement ps = con.prepareStatement(check)) {
                    ps.setInt(1, accountNo);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Account not found!");
                        }

                        balance = rs.getBigDecimal("balance");
                    }
                }

                if (balance.compareTo(amount) < 0) {
                    con.rollback();
                    System.out.println("Insufficient balance!");
                    return;
                }

                String update = "UPDATE accounts SET balance = balance - ? WHERE account_no=?";

                try (PreparedStatement ps = con.prepareStatement(update)) {
                    ps.setBigDecimal(1, amount);
                    ps.setInt(2, accountNo);
                    ps.executeUpdate();
                }

                String insert = "INSERT INTO transactions (account_no, transaction_type, amount) VALUES (?, 'WITHDRAW', ?)";

                try (PreparedStatement ps = con.prepareStatement(insert)) {
                    ps.setInt(1, accountNo);
                    ps.setBigDecimal(2, amount);
                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("\nWithdrawal successful!");
                System.out.println("Withdrawn Amount: Rs. " + amount);

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            System.out.println("Withdrawal failed: " + e.getMessage());
        }
    }

    public static void transactionHistory(int accountNo) {

        String query = "SELECT transaction_id, transaction_type, amount, transaction_date FROM transactions WHERE account_no=? ORDER BY transaction_id DESC";

        try (Connection con = connect();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, accountNo);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== TRANSACTION HISTORY ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("------------------------------------");
                    System.out.println("Transaction ID : " + rs.getInt("transaction_id"));
                    System.out.println("Type           : " + rs.getString("transaction_type"));
                    System.out.println("Amount         : Rs. " + rs.getBigDecimal("amount"));
                    System.out.println("Date           : " + rs.getTimestamp("transaction_date"));
                }

                if (!found) {
                    System.out.println("No transactions found.");
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public static void atmMenu(int accountNo) {

        while (true) {

            System.out.println("\n======================================");
            System.out.println("             ATM DASHBOARD");
            System.out.println("======================================");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit Money");
            System.out.println("3. Withdraw Money");
            System.out.println("4. Transaction History");
            System.out.println("5. Logout");
            System.out.println("======================================");

            System.out.print("Enter Your Choice: ");

            String input = sc.nextLine();

            switch (input) {

                case "1":
                    checkBalance(accountNo);
                    break;

                case "2":
                    deposit(accountNo);
                    break;

                case "3":
                    withdraw(accountNo);
                    break;

                case "4":
                    transactionHistory(accountNo);
                    break;

                case "5":
                    System.out.println("Logged out successfully!");
                    return;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }

    public static void main(String[] args) {

        while (true) {

            System.out.println("\n======================================");
            System.out.println("        ADVANCED ATM SIMULATION");
            System.out.println("======================================");
            System.out.println("1. Create Account");
            System.out.println("2. PIN Login");
            System.out.println("3. Exit");
            System.out.println("======================================");

            System.out.print("Enter Your Choice: ");

            String choice = sc.nextLine();

            switch (choice) {

                case "1":
                    createAccount();
                    break;

                case "2":
                    int accountNo = login();

                    if (accountNo != -1) {
                        atmMenu(accountNo);
                    }
                    break;

                case "3":
                    System.out.println("Thank you for using ATM Simulation!");
                    sc.close();
                    return;

                default:
                    System.out.println("Invalid choice! Try again.");
            }
        }
    }
}
