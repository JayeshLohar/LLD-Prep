// A fake for tests: sends nothing, only remembers the last message.
public class FakeSender implements MessageSender {
    String lastMessage;

    @Override
    public void send(String to, String message) {
        lastMessage = to + ": " + message;
    }
}
