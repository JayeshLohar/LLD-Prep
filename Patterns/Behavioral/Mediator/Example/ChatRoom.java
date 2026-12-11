import java.util.ArrayList;
import java.util.List;

// The concrete mediator: it keeps the users and passes each message to everyone else.
public class ChatRoom implements ChatMediator {
    private final List<User> users = new ArrayList<>();

    @Override
    public void addUser(User user) {
        users.add(user);
    }

    @Override
    public void send(String message, User from) {
        for (User user : users) {
            if (user != from) {
                user.receive(message, from.getName());
            }
        }
    }
}
