package smartbank;

import java.sql.*;

public class DBHelper {

    private static final String DB_URL = "jdbc:sqlite:smartbank.db";

    // Load driver and create tables
    public static void initialize() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            // Accounts table
            String accounts = "CREATE TABLE IF NOT EXISTS accounts ("
                    + "accNo TEXT PRIMARY KEY,"
                    + "name TEXT NOT NULL,"
                    + "pin TEXT NOT NULL,"
                    + "balance REAL NOT NULL"
                    + ");";
            stmt.execute(accounts);

            // Transactions table
            String transactions = "CREATE TABLE IF NOT EXISTS transactions ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "accNo TEXT NOT NULL,"
                    + "description TEXT NOT NULL,"
                    + "timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,"
                    + "FOREIGN KEY(accNo) REFERENCES accounts(accNo)"
                    + ");";
            stmt.execute(transactions);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Get connection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
}
