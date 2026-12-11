// Another adapter for a different SDK, with the same target interface.
public class PaypalAdapter implements PaymentProcessor {
    private final PaypalSdk paypal;

    public PaypalAdapter(PaypalSdk paypal) {
        this.paypal = paypal;
    }

    @Override
    public PaymentResult pay(String orderId, double amountInRupees) {
        PaypalReceipt receipt = paypal.executePayment(String.format("%.2f", amountInRupees), "INR", orderId);
        return new PaymentResult(receipt.isApproved(), receipt.getTransactionCode());
    }
}
