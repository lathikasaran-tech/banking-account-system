package bank;

import java.util.ArrayList;
import java.util.List;

/**
 * OOP: Abstraction - abstract base class. It cannot be instantiated; it holds
 * everything common to all accounts and leaves withdraw() and
 * getAccountType() for the subclasses to define.
 *
 * OOP: Abstraction - implements the Transactable interface.
 */
public abstract class Account implements Transactable {

    // OOP: Encapsulation - all fields are private; outside code cannot touch them.
    private final String accountNumber;
    private final String holderName;
    private double balance;
    private final List<String> transactions;

    public Account(String accountNumber, String holderName, double initialBalance) {
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Holder name cannot be empty.");
        }
        if (!Double.isFinite(initialBalance) || initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }
        this.accountNumber = accountNumber;
        this.holderName = holderName.trim();
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();
        transactions.add("Account opened with Rs. " + formatMoney(initialBalance));
    }

    // OOP: Encapsulation - getters only. There is NO setBalance(), so balance
    // can only change through deposit(), withdraw() and interest.
    public String getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    // OOP: Abstraction - each subclass decides its own account type name.
    public abstract String getAccountType();

    // OOP: Abstraction - each subclass decides its own withdrawal rule.
    @Override
    public abstract void withdraw(double amount) throws InsufficientFundsException;

    // Shared behaviour lives here once (no duplication in the subclasses).
    @Override
    public void deposit(double amount) {
        validateAmount(amount);
        credit(amount, "Deposit");
    }

    /** Rejects zero, negative, NaN and infinite amounts. Used by every operation. */
    protected void validateAmount(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }

    // OOP: Encapsulation - protected: only subclasses may reduce the balance,
    // and only after they have checked their own rule.
    protected void reduceBalance(double amount) {
        balance -= amount;
        transactions.add("Withdrawal: -Rs. " + formatMoney(amount)
                + " | Balance: Rs. " + formatMoney(balance));
    }

    /** Adds money to the balance and logs it (used by deposit and interest). */
    protected void credit(double amount, String label) {
        balance += amount;
        transactions.add(label + ": +Rs. " + formatMoney(amount)
                + " | Balance: Rs. " + formatMoney(balance));
    }

    public void printStatement() {
        System.out.println("\n========== ACCOUNT STATEMENT ==========");
        System.out.println("Holder  : " + holderName);
        System.out.println("Account : " + accountNumber);
        System.out.println("Type    : " + getAccountType());
        System.out.println("---------------------------------------");
        int count = 1;
        for (String entry : transactions) {
            System.out.println(count + ". " + entry);
            count++;
        }
        System.out.println("---------------------------------------");
        System.out.println("Total transactions: " + transactions.size());
        System.out.println("Final balance     : Rs. " + formatMoney(balance));
        System.out.println("=======================================");
    }

    public static String formatMoney(double amount) {
        return String.format("%.2f", amount);
    }

    @Override
    public String toString() {
        return accountNumber + " | " + getAccountType() + " | " + holderName
                + " | Rs. " + formatMoney(balance);
    }
}
