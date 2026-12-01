package bank;

/**
 * OOP: Inheritance - CurrentAccount IS-A Account (extends Account).
 */
public class CurrentAccount extends Account {

    public static final double OVERDRAFT_LIMIT = 5000.0;

    public CurrentAccount(String accountNumber, String holderName, double initialBalance) {
        super(accountNumber, holderName, initialBalance);
    }

    @Override
    public String getAccountType() {
        return "Current";
    }

    // OOP: Polymorphism - method overriding. Current rule: balance may go
    // down to -5000 (overdraft), but not below.
    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        validateAmount(amount);
        double balanceAfter = getBalance() - amount;
        if (balanceAfter < -OVERDRAFT_LIMIT) {
            throw new InsufficientFundsException(
                    "Overdraft limit of Rs. " + formatMoney(OVERDRAFT_LIMIT) + " exceeded.",
                    -OVERDRAFT_LIMIT - balanceAfter);
        }
        reduceBalance(amount);
    }
}
