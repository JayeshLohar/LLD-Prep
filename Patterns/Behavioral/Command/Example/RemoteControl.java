import java.util.ArrayDeque;
import java.util.Deque;

// The invoker: runs any command and remembers it, so the last one can be undone.
// It never knows what the command does or who the receiver is.
public class RemoteControl {
    private final Deque<Command> history = new ArrayDeque<>();

    public void press(Command command) {
        command.execute();
        history.push(command);
    }

    public void undo() {
        if (history.isEmpty()) {
            System.out.println("Nothing to undo");
            return;
        }
        history.pop().undo();
    }
}
