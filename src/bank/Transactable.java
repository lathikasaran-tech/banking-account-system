package bank;

/**
 * OOP: Abstraction - an interface declares WHAT an account can do
 * (deposit and withdraw) without saying HOW it is done.
 */
public interface Transactable {

    void deposit(double amount);

    void withdraw(double amount) throws InsufficientFundsException;
}
