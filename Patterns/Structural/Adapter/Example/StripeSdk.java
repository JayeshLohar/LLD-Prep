// Third-party SDK (the adaptee). It takes the amount in paise and a currency code, and has its own result type.
public class StripeSdk {
    public StripeCharge createCharge(long amountInSmallestUnit, String currency, String sourceToken) {
        System.out.println("[Stripe] charging " + amountInSmallestUnit + " " + currency);
        return new StripeCharge("ch_" + sourceToken, "succeeded");
    }
}
