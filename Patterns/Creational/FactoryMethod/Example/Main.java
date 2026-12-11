// Runnable example of the Factory Method pattern.
public class Main {

    public static void main(String[] args) {
        // The caller picks a creator once. After that it only knows NotificationService.
        NotificationService[] services = {new EmailService(), new SmsService(), new PushService()};

        for (NotificationService service : services) {
            service.notifyUser("Your order has shipped");
        }
    }
}
