package smartbank;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

public class SmartBank {
    private static final String FILE_NAME = "accounts.txt";
    private Map<String, Account> accounts = new HashMap<>();

    public SmartBank() {
        loadAccounts();
    }

    public boolean createAccount(String accNo, String name, double initialDeposit, String pin) {
        if (accounts.containsKey(accNo)) {
            return false;
        }
        Account acc = new Account(accNo, name, initialDeposit, pin);
        accounts.put(accNo, acc);
        saveAccounts();
        return true;
    }

    public boolean authenticate(String accNo, String pin) {
        Account acc = accounts.get(accNo);
        return acc != null && acc.verifyPin(pin);
    }

    public Account getAccount(String accNo) {
        return accounts.get(accNo);
    }

    public boolean deposit(String accNo, double amount) {
        Account acc = accounts.get(accNo);
        if (acc == null) return false;
        acc.deposit(amount);
        saveAccounts();
        return true;
    }

    public boolean withdraw(String accNo, double amount) {
        Account acc = accounts.get(accNo);
        if (acc == null) return false;
        boolean ok = acc.withdraw(amount);
        saveAccounts();
        return ok;
    }

    public boolean transfer(String fromAcc, String toAcc, double amount) {
        Account sender = accounts.get(fromAcc);
        Account receiver = accounts.get(toAcc);
        if (sender == null || receiver == null) return false;
        boolean ok = sender.transferTo(receiver, amount);
        saveAccounts();
        return ok;
    }

    public List<String> getTransactionHistory(String accNo) {
        Account acc = accounts.get(accNo);
        if (acc == null) return Collections.emptyList();
        return acc.getHistory();
    }

    private void saveAccounts() {
        File file = new File(FILE_NAME);
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (Account a : accounts.values()) {
                pw.println(a.serialize());
            }
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    private void loadAccounts() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
        try (Scanner sc = new Scanner(file)) {
            while (sc.hasNextLine()) {
                String line = sc.nextLine();
                Account a = Account.deserialize(line);
                if (a != null) accounts.put(a.getAccountNumber(), a);
            }
        } catch (Exception e) {
            System.out.println("Error loading accounts: " + e.getMessage());
        }
    }

    // For debugging / quick listing
    public List<String> listAccountNumbers() {
        return new ArrayList<>(accounts.keySet());
    }
}
