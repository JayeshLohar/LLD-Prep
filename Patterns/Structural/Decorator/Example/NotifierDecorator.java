// The base decorator: it is a Notifier and it also holds a Notifier, so decorators can be stacked.
public abstract class NotifierDecorator implements Notifier {
    protected final Notifier wrapped;

    protected NotifierDecorator(Notifier wrapped) {
        this.wrapped = wrapped;
    }

    // By default, just pass the call on. Subclasses add their own behavior around it.
    @Override
    public void send(String message) {
        wrapped.send(message);
    }
}
