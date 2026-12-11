// A concrete decorator: also posts to Slack.
public class SlackDecorator extends NotifierDecorator {

    public SlackDecorator(Notifier wrapped) {
        super(wrapped);
    }

    @Override
    public void send(String message) {
        super.send(message);
        System.out.println("Slack: " + message);
    }
}
