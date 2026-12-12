// Runnable example of Dependency Injection.
// Main is the "composition root": the one place that creates objects and wires them together.
public class Main {

    public static void main(String[] args) {
        // Same service, different dependency. NotificationService is not edited.
        new NotificationService(new EmailSender()).orderShipped("asha@example.com");
        new NotificationService(new SmsSender()).orderShipped("+1-555-0100");

        System.out.println("---");

        // In a test, inject a fake. Nothing is really sent.
        FakeSender fake = new FakeSender();
        new NotificationService(fake).orderShipped("test-user");
        System.out.println("Fake received -> " + fake.lastMessage);
    }
}
