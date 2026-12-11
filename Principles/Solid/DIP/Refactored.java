// Refactored version following Dependency Inversion Principle: both sides depend on an interface.
public class Refactored {

    interface MessageSender {
        void send(String message);
    }

    static class EmailSender implements MessageSender {
        public void send(String message) { System.out.println("Email: " + message); }
    }

    static class SmsSender implements MessageSender {
        public void send(String message) { System.out.println("SMS: " + message); }
    }

    // The service knows only the interface. The sender is passed in (dependency injection).
    static class NotificationService {
        private final MessageSender sender;

        NotificationService(MessageSender sender) {
            this.sender = sender;
        }

        void notifyUser(String message) {
            sender.send(message);
        }
    }

    public static void main(String[] args) {
        new NotificationService(new EmailSender()).notifyUser("Your order has shipped");
        new NotificationService(new SmsSender()).notifyUser("Your order has shipped");

        // In a test, pass a fake sender: no code in NotificationService changes.
        new NotificationService(message -> System.out.println("Fake: " + message)).notifyUser("test");
    }
}
