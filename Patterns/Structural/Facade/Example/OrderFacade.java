// The facade: one simple method that hides the four steps and their order.
public class OrderFacade {
    private final InventoryService inventory;
    private final PaymentService payment;
    private final ShippingService shipping;
    private final NotificationService notification;

    public OrderFacade(InventoryService inventory, PaymentService payment,
                       ShippingService shipping, NotificationService notification) {
        this.inventory = inventory;
        this.payment = payment;
        this.shipping = shipping;
        this.notification = notification;
    }

    // Returns the tracking id, or null if the order could not be placed.
    public String placeOrder(String orderId, double amount) {
        if (!inventory.reserve(orderId)) {
            return null;
        }
        if (!payment.charge(orderId, amount)) {
            inventory.release(orderId);      // undo the earlier step
            return null;
        }
        String trackingId = shipping.ship(orderId);
        notification.sendConfirmation(orderId, trackingId);
        return trackingId;
    }
}
