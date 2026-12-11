// Runnable example of the Adapter pattern.
public class Main {

    public static void main(String[] args) {
        CheckoutService withStripe = new CheckoutService(new StripeAdapter(new StripeSdk()));
        System.out.println(withStripe.checkout("order-101", 499.50));

        CheckoutService withPaypal = new CheckoutService(new PaypalAdapter(new PaypalSdk()));
        System.out.println(withPaypal.checkout("order-102", 1200));
    }
}
