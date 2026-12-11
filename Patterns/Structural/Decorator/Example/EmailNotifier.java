// The concrete component: the basic notifier that every stack starts from.
public class EmailNotifier implements Notifier {
    @Override
    public void send(String message) {
        System.out.println("Email: " + message);
    }
}
