import bank.BankSimulator;
import db.DatabaseConnection;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return; // stop if connection failed

        BankSimulator simulator = new BankSimulator(conn);
        simulator.run();

        try {
            conn.close();
            System.out.println("✅ Database connection closed.");
        } catch (Exception e) {
            System.out.println("⚠️ Could not close connection: " + e.getMessage());
        }
    }
}
