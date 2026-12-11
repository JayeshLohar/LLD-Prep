// Runnable example of the Decorator pattern.
public class Main {

    public static void main(String[] args) {
        // Plain notifier: email only.
        Notifier basic = new EmailNotifier();
        basic.send("Order shipped");

        System.out.println("---");

        // Wrap it to add SMS and Slack. No new class is needed for this combination.
        Notifier multi = new SlackDecorator(new SmsDecorator(new EmailNotifier()));
        multi.send("Order shipped");

        System.out.println("---");

        // Order matters. The outermost decorator runs first, so this mark reaches every channel.
        Notifier urgent = new UrgentDecorator(new SlackDecorator(new SmsDecorator(new EmailNotifier())));
        urgent.send("Payment failed");
    }
}
