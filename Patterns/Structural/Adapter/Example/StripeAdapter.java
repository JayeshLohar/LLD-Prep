// The adapter: it looks like a PaymentProcessor to our code and talks to the Stripe SDK underneath.
public class StripeAdapter implements PaymentProcessor {
    private final StripeSdk stripe;

    public StripeAdapter(StripeSdk stripe) {
        this.stripe = stripe;
    }

    @Override
    public PaymentResult pay(String orderId, double amountInRupees) {
        long paise = Math.round(amountInRupees * 100);                       // convert the unit
        StripeCharge charge = stripe.createCharge(paise, "INR", orderId);    // call the SDK's method
        return new PaymentResult("succeeded".equals(charge.getStatus()), charge.getId());  // convert the result
    }
}
