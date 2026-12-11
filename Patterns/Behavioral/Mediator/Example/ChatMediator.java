// The mediator: the only place that knows who talks to whom.
public interface ChatMediator {
    void addUser(User user);

    void send(String message, User from);
}
