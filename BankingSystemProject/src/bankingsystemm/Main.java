package bankingsystemm;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        BankSystem bank = new BankSystem();
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println();
            System.out.println("===== ADVANCED BANKING SYSTEM =====");
            System.out.println("1. Create Account");
            System.out.println("2. Login to Account");
            System.out.println("3. Exit");
            int choice = (int) readDouble(sc, "Enter your choice: ");

            switch (choice) {
                case 1:
                    createAccountFlow(bank, sc);
                    break;
                case 2:
                    loginFlow(bank, sc);
                    break;
                case 3:
                    System.out.println("Thank you for using the Banking System!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void createAccountFlow(BankSystem bank, Scanner sc) {
        System.out.print("Enter Account Number: ");
        String accNo = sc.nextLine().trim();
        String name = readValidName(sc, "Enter Name: ");
        String pin = readPin(sc, "Set a 4-digit PIN: ");
        double deposit = readDouble(sc, "Enter Initial Deposit: ");
        bank.createAccount(accNo, name, deposit, pin);
    }

    private static void loginFlow(BankSystem bank, Scanner sc) {
        System.out.print("Enter Account Number: ");
        String accNo = sc.nextLine().trim();
        System.out.print("Enter PIN: ");
        String pin = sc.nextLine().trim();

        if (!bank.authenticate(accNo, pin)) {
            System.out.println("Invalid credentials. Try again.");
            return;
        }

        int option = 0;
        while (option != 6) {
            System.out.println();
            System.out.println("----- ACCOUNT MENU -----");
            System.out.println("1. View Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Transaction History");
            System.out.println("6. Logout");
            option = (int) readDouble(sc, "Enter your choice: ");

            switch (option) {
                case 1:
                    bank.displayAccount(accNo);
                    break;
                case 2:
                    bank.deposit(accNo, readDouble(sc, "Enter amount to deposit: "));
                    break;
                case 3:
                    bank.withdraw(accNo, readDouble(sc, "Enter amount to withdraw: "));
                    break;
                case 4:
                    System.out.print("Enter Receiver Account Number: ");
                    String to = sc.nextLine().trim();
                    double amt = readDouble(sc, "Enter amount to transfer: ");
                    bank.transfer(accNo, to, amt);
                    break;
                case 5:
                    bank.showTransactionHistory(accNo);
                    break;
                case 6:
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = sc.nextLine().trim();
            try {
                double value = Double.parseDouble(input);
                if (value < 0) {
                    System.out.println("Please enter a positive number.");
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please try again.");
            }
        }
    }

    private static String readValidName(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String name = sc.nextLine().trim();
            if (name.matches("[a-zA-Z ]+")) {
                return name;
            } else {
                System.out.println("Invalid name. Letters only.");
            }
        }
    }

    private static String readPin(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String pin = sc.nextLine().trim();
            if (pin.matches("\\d{4}")) {
                return pin;
            } else {
                System.out.println("PIN must be 4 digits.");
            }
        }
    }
}
