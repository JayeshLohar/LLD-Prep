// The dependency's interface: anything that can send a message.
public interface MessageSender {
    void send(String to, String message);
}
