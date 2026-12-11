// The client: it only knows PaymentProcessor, so it works with any provider.
public class CheckoutService {
    private final PaymentProcessor processor;

    public CheckoutService(PaymentProcessor processor) {
        this.processor = processor;
    }

    public PaymentResult checkout(String orderId, double amountInRupees) {
        return processor.pay(orderId, amountInRupees);
    }
}
