// Violation of Dependency Inversion Principle: high-level code depends on a concrete low-level class.
public class Violation {

    static class EmailSender {
        void send(String message) { System.out.println("Email: " + message); }
    }

    // The service creates and uses EmailSender directly.
    static class NotificationService {
        private final EmailSender sender = new EmailSender();

        void notifyUser(String message) {
            sender.send(message);
        }
    }

    public static void main(String[] args) {
        // To use SMS, or a fake sender in a test, you must edit NotificationService.
        new NotificationService().notifyUser("Your order has shipped");
    }
}
