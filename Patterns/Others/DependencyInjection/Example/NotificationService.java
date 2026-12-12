// The client: it needs a MessageSender, but it does not create one.
// The sender is given to it from outside (constructor injection).
public class NotificationService {
    private final MessageSender sender;

    public NotificationService(MessageSender sender) {
        this.sender = sender;
    }

    public void orderShipped(String customer) {
        sender.send(customer, "Your order has shipped");
    }
}
