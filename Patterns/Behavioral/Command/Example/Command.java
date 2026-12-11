// The command: a request wrapped in an object, so it can be stored, passed around and undone.
public interface Command {
    void execute();

    void undo();
}
