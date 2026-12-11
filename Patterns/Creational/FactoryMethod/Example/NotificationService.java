// The creator: it uses a Notification but lets subclasses decide which one to create.
public abstract class NotificationService {

    // The factory method. Subclasses override it.
    protected abstract Notification createNotification();

    // Shared logic that works with any Notification, without knowing its class.
    public void notifyUser(String message) {
        Notification notification = createNotification();
        notification.send("[" + message.length() + " chars] " + message);
    }
}
