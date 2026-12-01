package bank;

/**
 * OOP: Inheritance - SavingsAccount IS-A Account (extends Account).
 */
public class SavingsAccount extends Account {

    public static final double MINIMUM_BALANCE = 500.0;
    public static final double DEFAULT_INTEREST_RATE = 4.0; // percent

    private final double interestRate;

    public SavingsAccount(String accountNumber, String holderName, double initialBalance) {
        super(accountNumber, holderName, initialBalance);
        this.interestRate = DEFAULT_INTEREST_RATE;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    // OOP: Polymorphism - method overriding. Savings rule: Rs. 500 must remain.
    @Override
    public void withdraw(double amount) throws InsufficientFundsException {
        validateAmount(amount);
        double balanceAfter = getBalance() - amount;
        if (balanceAfter < MINIMUM_BALANCE) {
            throw new InsufficientFundsException(
                    "Savings account must keep a minimum balance of Rs. "
                            + formatMoney(MINIMUM_BALANCE) + ".",
                    MINIMUM_BALANCE - balanceAfter);
        }
        reduceBalance(amount);
    }

    /** Adds one period of interest to the balance and returns the amount added. */
    public double addInterest() {
        double interest = Math.round(getBalance() * interestRate) / 100.0;
        if (interest > 0) {
            credit(interest, "Interest (" + interestRate + "%)");
        }
        return interest;
    }

    public double getInterestRate() {
        return interestRate;
    }
}
