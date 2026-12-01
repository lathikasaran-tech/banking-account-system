package bank;

/**
 * OOP: Exception handling - a custom CHECKED exception (extends Exception).
 * Callers are forced by the compiler to handle it with try/catch or "throws".
 */
public class InsufficientFundsException extends Exception {

    private static final long serialVersionUID = 1L;

    private final double shortfall; // how much money was missing

    public InsufficientFundsException(String message, double shortfall) {
        super(message + " Shortfall: Rs. " + Account.formatMoney(shortfall));
        this.shortfall = shortfall;
    }

    public double getShortfall() {
        return shortfall;
    }
}
