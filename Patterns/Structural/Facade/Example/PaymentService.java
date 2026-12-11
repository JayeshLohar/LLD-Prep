// Subsystem class 2: takes the money.
public class PaymentService {
    private static final double LIMIT = 10_000;

    public boolean charge(String orderId, double amount) {
        boolean ok = amount <= LIMIT;
        System.out.println("[Payment] " + (ok ? "charged " : "declined ") + amount + " for " + orderId);
        return ok;
    }
}
