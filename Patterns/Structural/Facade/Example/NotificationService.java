// Subsystem class 4: tells the customer.
public class NotificationService {
    public void sendConfirmation(String orderId, String trackingId) {
        System.out.println("[Notification] sent confirmation for " + orderId + " (" + trackingId + ")");
    }
}
