import java.util.ArrayDeque;
import java.util.Deque;

// The caretaker: it keeps the snapshots, but never looks inside them.
public class History {
    private final Deque<TextEditor.EditorSnapshot> snapshots = new ArrayDeque<>();

    public void push(TextEditor.EditorSnapshot snapshot) {
        snapshots.push(snapshot);
    }

    public TextEditor.EditorSnapshot pop() {
        return snapshots.pop();
    }

    public boolean isEmpty() {
        return snapshots.isEmpty();
    }
}
