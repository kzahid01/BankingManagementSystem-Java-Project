package smartbank;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private String accountNumber;
    private String accountHolderName;
    private double balance;
    private String pin;
    private List<String> history;

    public Account(String accountNumber, String accountHolderName, double initialDeposit, String pin) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = initialDeposit;
        this.pin = pin;
        this.history = new ArrayList<>();
        history.add("Account created with balance " + initialDeposit);
    }

    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolderName() { return accountHolderName; }
    public double getBalance() { return balance; }

    public boolean verifyPin(String inputPin) {
        return pin != null && pin.equals(inputPin);
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            history.add("Deposited " + amount);
        } else {
            history.add("Failed deposit attempt: " + amount);
        }
    }

    public boolean withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            history.add("Withdrew " + amount);
            return true;
        } else {
            history.add("Failed withdraw attempt: " + amount);
            return false;
        }
    }

    public boolean transferTo(Account receiver, double amount) {
        if (receiver == null) return false;
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            receiver.balance += amount;
            history.add("Transferred " + amount + " to " + receiver.accountNumber);
            receiver.history.add("Received " + amount + " from " + accountNumber);
            return true;
        } else {
            history.add("Failed transfer attempt: " + amount + " to " + (receiver != null ? receiver.accountNumber : "null"));
            return false;
        }
    }

    public List<String> getHistory() {
        return new ArrayList<>(history);
    }

    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("----- ACCOUNT DETAILS -----\n");
        sb.append("Account Number: ").append(accountNumber).append("\n");
        sb.append("Name: ").append(accountHolderName).append("\n");
        sb.append("Balance: ").append(balance).append("\n");
        return sb.toString();
    }

    // Serialization format: accNo,name,balance,pin,historyItem1|historyItem2|
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append(escape(accountNumber)).append(",");
        sb.append(escape(accountHolderName)).append(",");
        sb.append(balance).append(",");
        sb.append(escape(pin)).append(",");
        for (String h : history) {
            sb.append(escape(h)).append("|");
        }
        return sb.toString();
    }

    public static Account deserialize(String line) {
        try {
            String[] parts = line.split(",", 5);
            if (parts.length < 4) return null;
            String accNo = unescape(parts[0]);
            String name = unescape(parts[1]);
            double bal = Double.parseDouble(parts[2]);
            String pin = unescape(parts[3]);
            Account acc = new Account(accNo, name, bal, pin);
            acc.history.clear();
            if (parts.length >= 5 && parts[4] != null && !parts[4].isEmpty()) {
                String[] hist = parts[4].split("\\|");
                for (String h : hist) {
                    if (h.trim().isEmpty()) continue;
                    acc.history.add(unescape(h));
                }
            }
            return acc;
        } catch (Exception e) {
            return null;
        }
    }

    // simple escaping so commas and pipes inside text do not break serialization
    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace(",", "\\c").replace("|", "\\p");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        return s.replace("\\p", "|").replace("\\c", ",").replace("\\\\", "\\");
    }
}
