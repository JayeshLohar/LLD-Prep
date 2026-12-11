// A concrete decorator that changes the message before passing it on.
public class UrgentDecorator extends NotifierDecorator {

    public UrgentDecorator(Notifier wrapped) {
        super(wrapped);
    }

    @Override
    public void send(String message) {
        super.send("URGENT: " + message);
    }
}
