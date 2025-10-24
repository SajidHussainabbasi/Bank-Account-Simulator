package bank;

import java.sql.*;
import java.util.Scanner;

public class BankSimulator {
    private final Connection conn;
    private final Scanner sc;

    public BankSimulator(Connection conn) {
        this.conn = conn;
        this.sc = new Scanner(System.in);
    }

    // ==================== Table & Account ====================
    public void createTable() {
        try (Statement stmt = conn.createStatement()) {
            String sql = """
                CREATE TABLE IF NOT EXISTS accounts (
                    id SERIAL PRIMARY KEY,
                    owner VARCHAR(100) NOT NULL,
                    balance NUMERIC(12,2) DEFAULT 0
                )
            """;
            stmt.execute(sql);
            System.out.println("✅ Table 'accounts' ready.");
        } catch (SQLException e) {
            System.out.println("❌ Error creating table: " + e.getMessage());
        }
    }

    public void createAccountInteractive() {
        try {
            System.out.print("Enter account holder name: ");
            String owner = sc.nextLine().trim();
            System.out.print("Enter initial balance: ");
            double balance = Double.parseDouble(sc.nextLine().trim());
            if (balance < 0) {
                System.out.println("❌ Balance cannot be negative.");
                return;
            }

            String sql = "INSERT INTO accounts (owner, balance) VALUES (?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, owner);
                ps.setDouble(2, balance);
                ps.executeUpdate();
                System.out.println("✅ Account created for " + owner);
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number entered.");
        } catch (SQLException e) {
            System.out.println("❌ Database error: " + e.getMessage());
        }
    }

    // ==================== Deposit ====================
    public void depositInteractive() {
        try {
            System.out.print("Enter account ID to deposit into: ");
            int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Enter amount to deposit: ");
            double amount = Double.parseDouble(sc.nextLine().trim());
            if (amount <= 0) {
                System.out.println("❌ Amount must be greater than zero.");
                return;
            }

            conn.setAutoCommit(false); // make deposit transactional
            String sql = "UPDATE accounts SET balance = balance + ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, amount);
                ps.setInt(2, id);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("✅ Deposit successful");
                    conn.commit();
                } else {
                    System.out.println("⚠️ Account not found!");
                    conn.rollback();
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number.");
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            System.out.println("❌ Database error: " + e.getMessage());
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { /* ignore */ }
        }
    }

    // ==================== Withdraw ====================
    public void withdrawInteractive() {
        try {
            System.out.print("Enter account ID to withdraw from: ");
            int id = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Enter amount to withdraw: ");
            double amount = Double.parseDouble(sc.nextLine().trim());
            if (amount <= 0) {
                System.out.println("❌ Amount must be greater than zero.");
                return;
            }

            conn.setAutoCommit(false);
            double balance = getBalance(id);
            if (balance < amount) {
                System.out.println("❌ Insufficient funds.");
                conn.rollback();
                return;
            }

            String sql = "UPDATE accounts SET balance = balance - ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, amount);
                ps.setInt(2, id);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("✅ Withdrawal successful");
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number.");
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            System.out.println("❌ Database error: " + e.getMessage());
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { /* ignore */ }
        }
    }

    // ==================== Transfer ====================
    public void transferInteractive() {
        try {
            System.out.print("Enter sender account ID: ");
            int fromId = Integer.parseInt(sc.nextLine().trim());
            System.out.print("Enter receiver account ID: ");
            int toId = Integer.parseInt(sc.nextLine().trim());
            if (fromId == toId) {
                System.out.println("❌ Sender and receiver must be different.");
                return;
            }
            System.out.print("Enter amount to transfer: ");
            double amount = Double.parseDouble(sc.nextLine().trim());
            if (amount <= 0) {
                System.out.println("❌ Amount must be greater than zero.");
                return;
            }

            conn.setAutoCommit(false);
            double fromBalance = getBalance(fromId);
            double toBalance = getBalance(toId);

            if (fromBalance < amount) {
                System.out.println("❌ Insufficient funds in sender's account.");
                conn.rollback();
                return;
            }

            try (PreparedStatement ps = conn.prepareStatement("UPDATE accounts SET balance = ? WHERE id = ?")) {
                ps.setDouble(1, fromBalance - amount);
                ps.setInt(2, fromId);
                ps.executeUpdate();

                ps.setDouble(1, toBalance + amount);
                ps.setInt(2, toId);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("✅ Transfer successful");
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid number.");
        } catch (SQLException e) {
            try { conn.rollback(); } catch (SQLException ex) { /* ignore */ }
            System.out.println("❌ Database error: " + e.getMessage());
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException e) { /* ignore */ }
        }
    }

    // ==================== Show All Accounts ====================
    public void showAllAccounts() {
        String sql = "SELECT id, owner, balance FROM accounts";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            System.out.println("\n--- All Accounts ---");
            while (rs.next()) {
                System.out.printf("ID: %d | Owner: %s | Balance: %.2f%n",
                        rs.getInt("id"),
                        rs.getString("owner"),
                        rs.getDouble("balance"));
            }
        } catch (SQLException e) {
            System.out.println("❌ Database error: " + e.getMessage());
        }
    }

    private double getBalance(int id) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("balance");
            throw new SQLException("Account not found with ID: " + id);
        }
    }

    // ==================== Interactive Menu ====================
    public void run() {
        createTable();
        boolean running = true;
        while (running) {
            System.out.println("\n===== 💰 BANK MENU =====");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Show All Accounts");
            System.out.println("6. Exit");
            System.out.print("Choose an option: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1" -> createAccountInteractive();
                case "2" -> depositInteractive();
                case "3" -> withdrawInteractive();
                case "4" -> transferInteractive();
                case "5" -> showAllAccounts();
                case "6" -> {
                    running = false;
                    System.out.println("Exiting. Goodbye!");
                }
                default -> System.out.println("❌ Invalid option. Try again.");
            }
        }
    }
}
