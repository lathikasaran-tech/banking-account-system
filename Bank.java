package bank;

import java.util.ArrayList;
import java.util.List;

/**
 * OOP: Composition - a Bank HAS-A list of Accounts. The accounts are created
 * and owned by the bank.
 */
public class Bank {

    private final List<Account> accounts = new ArrayList<>();
    private int nextSavingsNumber = 101;
    private int nextCurrentNumber = 201;

    /** Opens an account. type is 'S' (savings) or 'C' (current). */
    public Account openAccount(char type, String holderName, double initialBalance) {
        Account account;
        if (type == 'S') {
            account = new SavingsAccount("S" + nextSavingsNumber, holderName, initialBalance);
            nextSavingsNumber++;
        } else if (type == 'C') {
            account = new CurrentAccount("C" + nextCurrentNumber, holderName, initialBalance);
            nextCurrentNumber++;
        } else {
            throw new IllegalArgumentException("Unknown account type: " + type);
        }
        // The number counter only moves after the account was created
        // successfully, so a rejected name or balance never wastes a number.
        accounts.add(account);
        return account;
    }

    /** Returns the account with this number, or null if it does not exist. */
    public Account findAccount(String accountNumber) {
        if (accountNumber == null) {
            return null;
        }
        for (Account account : accounts) {
            if (account.getAccountNumber().equalsIgnoreCase(accountNumber.trim())) {
                return account;
            }
        }
        return null;
    }

    /**
     * Moves money between two accounts.
     * Safe: the withdrawal happens FIRST. If it throws, the deposit line is
     * never reached, so neither balance changes.
     */
    public void transfer(String fromNumber, String toNumber, double amount)
            throws InsufficientFundsException {
        Account from = findAccount(fromNumber);
        Account to = findAccount(toNumber);
        if (from == null) {
            throw new IllegalArgumentException("Source account not found: " + fromNumber);
        }
        if (to == null) {
            throw new IllegalArgumentException("Destination account not found: " + toNumber);
        }
        if (from == to) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }
        // OOP: Polymorphism - 'from' is an Account reference, but the
        // withdraw() that runs is SavingsAccount's or CurrentAccount's own.
        from.withdraw(amount);
        to.deposit(amount);
    }

    public void showAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts yet.");
            return;
        }
        System.out.println("\n---------- ALL ACCOUNTS ----------");
        for (Account account : accounts) {
            System.out.println(account); // OOP: Polymorphism - uses each account's getAccountType()
        }
        System.out.println("----------------------------------");
    }
}
