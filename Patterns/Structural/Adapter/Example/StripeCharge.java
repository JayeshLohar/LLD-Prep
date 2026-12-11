// Third-party class (we cannot change it).
public class StripeCharge {
    private final String id;
    private final String status;

    public StripeCharge(String id, String status) {
        this.id = id;
        this.status = status;
    }

    public String getId() { return id; }

    public String getStatus() { return status; }
}
