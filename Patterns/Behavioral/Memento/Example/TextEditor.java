// The originator: it owns the state and can save it to, and restore it from, a snapshot.
public class TextEditor {
    private String text = "";

    public void type(String more) {
        text += more;
    }

    public String getText() {
        return text;
    }

    // Save the current state into a memento.
    public EditorSnapshot save() {
        return new EditorSnapshot(text);
    }

    // Go back to the state held in a memento.
    public void restore(EditorSnapshot snapshot) {
        this.text = snapshot.text;
    }

    // The memento. It is nested and its field is private to the editor, so nobody else can read or change it.
    public static class EditorSnapshot {
        private final String text;

        private EditorSnapshot(String text) {
            this.text = text;
        }
    }
}
