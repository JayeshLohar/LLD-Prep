// Third-party class (we cannot change it).
public class PaypalReceipt {
    private final boolean approved;
    private final String transactionCode;

    public PaypalReceipt(boolean approved, String transactionCode) {
        this.approved = approved;
        this.transactionCode = transactionCode;
    }

    public boolean isApproved() { return approved; }

    public String getTransactionCode() { return transactionCode; }
}
