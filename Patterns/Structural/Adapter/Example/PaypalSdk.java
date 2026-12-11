// Third-party SDK (the adaptee). It takes the amount as text and uses different method and type names.
public class PaypalSdk {
    public PaypalReceipt executePayment(String amountText, String currencyCode, String orderRef) {
        System.out.println("[PayPal] paying " + amountText + " " + currencyCode);
        return new PaypalReceipt(true, "PP-" + orderRef);
    }
}
