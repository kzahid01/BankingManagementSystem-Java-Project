package bankingsystemm;

import java.io.*;
import java.util.*;

public class BankSystem {
    private static final String FILE_NAME = "accounts.txt";
    private Map<String, BankAccount> accounts = new HashMap<>();

    public BankSystem() {
        loadAccounts();
    }

    public void createAccount(String accNo, String name, double initialDeposit, String pin) {
        if (accounts.containsKey(accNo)) {
            System.out.println("Account already exists!");
            return;
        }
        BankAccount account = new BankAccount(accNo, name, initialDeposit, pin);
        accounts.put(accNo, account);
        saveAccounts();
        System.out.println("✅ Account created successfully!");
    }

    public boolean authenticate(String accNo, String pin) {
        BankAccount acc = accounts.get(accNo);
        return acc != null && acc.verifyPin(pin);
    }

    public void displayAccount(String accNo) {
        BankAccount acc = accounts.get(accNo);
        if (acc != null) acc.display();
        else System.out.println("Account not found.");
    }

    public void deposit(String accNo, double amount) {
        BankAccount acc = accounts.get(accNo);
        if (acc != null) {
            acc.deposit(amount);
            saveAccounts();
        } else System.out.println("Account not found.");
    }

    public void withdraw(String accNo, double amount) {
        BankAccount acc = accounts.get(accNo);
        if (acc != null) {
            acc.withdraw(amount);
            saveAccounts();
        } else System.out.println("Account not found.");
    }

    public void transfer(String fromAcc, String toAcc, double amount) {
        BankAccount sender = accounts.get(fromAcc);
        BankAccount receiver = accounts.get(toAcc);
        if (sender != null && receiver != null) {
            if (sender.transfer(receiver, amount)) {
                saveAccounts();
            }
        } else {
            System.out.println("One or both accounts not found.");
        }
    }

    public void showTransactionHistory(String accNo) {
        BankAccount acc = accounts.get(accNo);
        if (acc != null) acc.showHistory();
        else System.out.println("Account not found.");
    }

    private void saveAccounts() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (BankAccount acc : accounts.values()) {
                writer.println(acc.serialize());
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    private void loadAccounts() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (Scanner scanner = new Scanner(file)) {
            while (scanner.hasNextLine()) {
                BankAccount acc = BankAccount.deserialize(scanner.nextLine());
                if (acc != null) accounts.put(acc.getAccountNumber(), acc);
            }
        } catch (Exception e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
    }

    // Inner class for account
    static class BankAccount {
        private String accountNumber;
        private String accountHolderName;
        private double balance;
        private String pin;
        private List<String> history = new ArrayList<>();

        public BankAccount(String accNo, String name, double bal, String pin) {
            this.accountNumber = accNo;
            this.accountHolderName = name;
            this.balance = bal;
            this.pin = pin;
            history.add("Account created with balance " + bal);
        }

        public String getAccountNumber() {
            return accountNumber;
        }

        public boolean verifyPin(String inputPin) {
            return pin.equals(inputPin);
        }

        public void display() {
            System.out.println("----- ACCOUNT DETAILS -----");
            System.out.println("Account Number: " + accountNumber);
            System.out.println("Name: " + accountHolderName);
            System.out.println("Balance: " + balance);
        }

        public void deposit(double amount) {
            if (amount > 0) {
                balance += amount;
                history.add("Deposited " + amount);
                System.out.println("Deposit successful. New balance: " + balance);
            } else {
                System.out.println("Invalid amount.");
            }
        }

        public void withdraw(double amount) {
            if (amount > 0 && amount <= balance) {
                balance -= amount;
                history.add("Withdrew " + amount);
                System.out.println("Withdrawal successful. New balance: " + balance);
            } else {
                System.out.println("Insufficient funds or invalid amount.");
            }
        }

        public boolean transfer(BankAccount receiver, double amount) {
            if (amount > 0 && amount <= balance) {
                balance -= amount;
                receiver.balance += amount;
                history.add("Transferred " + amount + " to " + receiver.accountNumber);
                receiver.history.add("Received " + amount + " from " + accountNumber);
                System.out.println("Transfer successful.");
                return true;
            } else {
                System.out.println("Transfer failed.");
                return false;
            }
        }

        public void showHistory() {
            System.out.println("----- TRANSACTION HISTORY -----");
            for (String h : history) System.out.println(h);
        }

        public String serialize() {
            StringBuilder sb = new StringBuilder();
            sb.append(accountNumber).append(",").append(accountHolderName).append(",")
              .append(balance).append(",").append(pin).append(",");
            for (String h : history) sb.append(h.replace(",", ";")).append("|");
            return sb.toString();
        }

        public static BankAccount deserialize(String line) {
            try {
                String[] parts = line.split(",", 5);
                String accNo = parts[0];
                String name = parts[1];
                double bal = Double.parseDouble(parts[2]);
                String pin = parts[3];
                BankAccount acc = new BankAccount(accNo, name, bal, pin);
                acc.history.clear();
                if (parts.length >= 5) {
                    String[] histParts = parts[4].split("\\|");
                    for (String h : histParts) {
                        if (!h.trim().isEmpty()) acc.history.add(h.replace(";", ","));
                    }
                }
                return acc;
            } catch (Exception e) {
                return null;
            }
        }
    }
}
