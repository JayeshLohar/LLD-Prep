// Subsystem class 3: books the delivery.
public class ShippingService {
    public String ship(String orderId) {
        String trackingId = "TRK-" + orderId;
        System.out.println("[Shipping] booked delivery " + trackingId);
        return trackingId;
    }
}
