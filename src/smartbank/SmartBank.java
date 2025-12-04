package smartbank;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SmartBank {
    // Get account details
public Account getAccount(String accNo) {
    try (Connection conn = DBHelper.getConnection()) {
        String query = "SELECT accNo, name, balance FROM accounts WHERE accNo=?";
        PreparedStatement ps = conn.prepareStatement(query);
        ps.setString(1, accNo);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            Account a = new Account(accNo, name, bal, pin);
            a.setAccountNumber(rs.getString("accNo"));
            a.setAccountHolderName(rs.getString("name"));
            a.setBalance(rs.getDouble("balance"));
            a.setHistory(getTransactionHistory(accNo));
            return a;
        }
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}


    // Create tables if not exist
    public SmartBank() {
        DBHelper.initialize();
    }

    // Create account
    public boolean createAccount(String accNo, String name, double initialDeposit, String pin) {
        try (Connection conn = DBHelper.getConnection()) {
            String check = "SELECT accNo FROM accounts WHERE accNo=?";
            PreparedStatement ps = conn.prepareStatement(check);
            ps.setString(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return false;

            String insert = "INSERT INTO accounts(accNo, name, pin, balance) VALUES(?,?,?,?)";
            ps = conn.prepareStatement(insert);
            ps.setString(1, accNo);
            ps.setString(2, name);
            ps.setString(3, pin);
            ps.setDouble(4, initialDeposit);
            ps.executeUpdate();

            addTransaction(accNo, "Account created with balance " + initialDeposit);
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Authenticate
    public boolean authenticate(String accNo, String pin) {
        try (Connection conn = DBHelper.getConnection()) {
            String query = "SELECT pin FROM accounts WHERE accNo=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getString("pin").equals(pin);
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Deposit
    public boolean deposit(String accNo, double amount) {
        try (Connection conn = DBHelper.getConnection()) {
            String update = "UPDATE accounts SET balance = balance + ? WHERE accNo=?";
            PreparedStatement ps = conn.prepareStatement(update);
            ps.setDouble(1, amount);
            ps.setString(2, accNo);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                addTransaction(accNo, "Deposited " + amount);
                return true;
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Withdraw
    public boolean withdraw(String accNo, double amount) {
        try (Connection conn = DBHelper.getConnection()) {
            String query = "SELECT balance FROM accounts WHERE accNo=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                double bal = rs.getDouble("balance");
                if (amount <= bal) {
                    String update = "UPDATE accounts SET balance = balance - ? WHERE accNo=?";
                    ps = conn.prepareStatement(update);
                    ps.setDouble(1, amount);
                    ps.setString(2, accNo);
                    ps.executeUpdate();
                    addTransaction(accNo, "Withdrew " + amount);
                    return true;
                }
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Transfer
    public boolean transfer(String fromAcc, String toAcc, double amount) {
        try (Connection conn = DBHelper.getConnection()) {
            conn.setAutoCommit(false);

            String query = "SELECT balance FROM accounts WHERE accNo=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, fromAcc);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return false;
            double senderBal = rs.getDouble("balance");
            if (senderBal < amount) return false;

            String withdraw = "UPDATE accounts SET balance = balance - ? WHERE accNo=?";
            ps = conn.prepareStatement(withdraw);
            ps.setDouble(1, amount);
            ps.setString(2, fromAcc);
            ps.executeUpdate();

            String deposit = "UPDATE accounts SET balance = balance + ? WHERE accNo=?";
            ps = conn.prepareStatement(deposit);
            ps.setDouble(1, amount);
            ps.setString(2, toAcc);
            ps.executeUpdate();

            addTransaction(fromAcc, "Transferred " + amount + " to " + toAcc);
            addTransaction(toAcc, "Received " + amount + " from " + fromAcc);

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Get balance
    public double getBalance(String accNo) {
        try (Connection conn = DBHelper.getConnection()) {
            String query = "SELECT balance FROM accounts WHERE accNo=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, accNo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("balance");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // Transaction history
    public List<String> getTransactionHistory(String accNo) {
        List<String> history = new ArrayList<>();
        try (Connection conn = DBHelper.getConnection()) {
            String query = "SELECT description, timestamp FROM transactions WHERE accNo=? ORDER BY timestamp ASC";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, accNo);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                history.add(rs.getString("timestamp") + ": " + rs.getString("description"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return history;
    }

    // Add transaction
    private void addTransaction(String accNo, String description) {
        try (Connection conn = DBHelper.getConnection()) {
            String insert = "INSERT INTO transactions(accNo, description) VALUES(?,?)";
            PreparedStatement ps = conn.prepareStatement(insert);
            ps.setString(1, accNo);
            ps.setString(2, description);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
