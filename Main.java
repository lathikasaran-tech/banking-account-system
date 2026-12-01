package bank;

import java.util.NoSuchElementException;
import java.util.Scanner;

/** Menu-driven console entry point. */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final Bank bank = new Bank();

    public static void main(String[] args) {
        loadDemoAccounts();
        try {
            runMenu();
        } catch (NoSuchElementException e) {
            System.out.println("\nInput ended.");
        }
        System.out.println("Thank you for using the Bank Account System. Goodbye!");
    }

    private static void loadDemoAccounts() {
        bank.openAccount('S', "Asha Raman", 10000);
        bank.openAccount('C', "Ravi Kumar", 2000);
        System.out.println("Welcome! Two demo accounts are pre-loaded:");
        bank.showAllAccounts();
    }

    private static void runMenu() {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");
            running = handleChoice(choice);
        }
    }

    private static void printMenu() {
        System.out.println("\n===== BANK ACCOUNT SYSTEM =====");
        System.out.println("1. Open Savings Account");
        System.out.println("2. Open Current Account");
        System.out.println("3. Deposit");
        System.out.println("4. Withdraw");
        System.out.println("5. Transfer");
        System.out.println("6. Show Statement");
        System.out.println("7. Show All Accounts");
        System.out.println("8. Add Interest (savings only)");
        System.out.println("9. Exit");
    }

    /** Runs the chosen option. Returns false when the user chooses Exit. */
    private static boolean handleChoice(int choice) {
        switch (choice) {
            case 1: openAccount('S'); break;
            case 2: openAccount('C'); break;
            case 3: deposit(); break;
            case 4: withdraw(); break;
            case 5: transfer(); break;
            case 6: showStatement(); break;
            case 7: bank.showAllAccounts(); break;
            case 8: addInterest(); break;
            case 9: return false;
            default: System.out.println("Invalid choice. Please enter a number from 1 to 9.");
        }
        return true;
    }

    private static void openAccount(char type) {
        String name = readText("Enter holder name: ");
        double initialBalance = readAmount("Enter initial balance: ");
        try {
            Account account = bank.openAccount(type, name, initialBalance);
            System.out.println("Account opened: " + account);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void deposit() {
        Account account = askForAccount("Enter account number: ");
        if (account == null) {
            return;
        }
        double amount = readAmount("Enter amount to deposit: ");
        try {
            account.deposit(amount);
            System.out.println("Deposit successful. New balance: Rs. "
                    + Account.formatMoney(account.getBalance()));
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void withdraw() {
        Account account = askForAccount("Enter account number: ");
        if (account == null) {
            return;
        }
        double amount = readAmount("Enter amount to withdraw: ");
        try {
            account.withdraw(amount); // OOP: Polymorphism - runs the subclass's rule
            System.out.println("Withdrawal successful. New balance: Rs. "
                    + Account.formatMoney(account.getBalance()));
        } catch (InsufficientFundsException e) {
            System.out.println("Withdrawal rejected: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void transfer() {
        String fromNumber = readText("Enter source account number: ");
        String toNumber = readText("Enter destination account number: ");
        double amount = readAmount("Enter amount to transfer: ");
        try {
            bank.transfer(fromNumber, toNumber, amount);
            System.out.println("Transfer successful.");
            System.out.println("  " + bank.findAccount(fromNumber));
            System.out.println("  " + bank.findAccount(toNumber));
        } catch (InsufficientFundsException e) {
            System.out.println("Transfer failed (no money moved): " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    private static void showStatement() {
        Account account = askForAccount("Enter account number: ");
        if (account != null) {
            account.printStatement();
        }
    }

    private static void addInterest() {
        Account account = askForAccount("Enter savings account number: ");
        if (account == null) {
            return;
        }
        if (account instanceof SavingsAccount) {
            SavingsAccount savings = (SavingsAccount) account;
            double interest = savings.addInterest();
            System.out.println("Interest added: Rs. " + Account.formatMoney(interest)
                    + ". New balance: Rs. " + Account.formatMoney(savings.getBalance()));
        } else {
            System.out.println("Interest applies to savings accounts only.");
        }
    }

    // ---------- input helpers (keep the menu methods short) ----------

    /** Asks for an account number; prints a message and returns null if not found. */
    private static Account askForAccount(String prompt) {
        String number = readText(prompt);
        Account account = bank.findAccount(number);
        if (account == null) {
            System.out.println("Account not found: " + number);
        }
        return account;
    }

    private static String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /** Keeps asking until the user types a whole number. */
    private static int readInt(String prompt) {
        while (true) {
            String text = readText(prompt);
            try {
                return Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    /** Keeps asking until the user types a valid number (sign is checked by Account). */
    private static double readAmount(String prompt) {
        while (true) {
            String text = readText(prompt);
            try {
                double value = Double.parseDouble(text);
                if (Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // fall through to the message below
            }
            System.out.println("Invalid input. Please enter a number, e.g. 1500 or 250.75");
        }
    }
}
