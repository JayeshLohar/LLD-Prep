// The colleague: it knows only the mediator, never the other users.
public class User {
    private final String name;
    private final ChatMediator mediator;

    public User(String name, ChatMediator mediator) {
        this.name = name;
        this.mediator = mediator;
        mediator.addUser(this);
    }

    public String getName() {
        return name;
    }

    public void send(String message) {
        System.out.println(name + " sends: " + message);
        mediator.send(message, this);
    }

    public void receive(String message, String from) {
        System.out.println("  " + name + " got \"" + message + "\" from " + from);
    }
}
