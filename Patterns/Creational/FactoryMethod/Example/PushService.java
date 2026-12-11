// A concrete creator.
public class PushService extends NotificationService {
    @Override
    protected Notification createNotification() {
        return new PushNotification();
    }
}
