// The target: the interface our application already uses.
public interface PaymentProcessor {
    PaymentResult pay(String orderId, double amountInRupees);
}
