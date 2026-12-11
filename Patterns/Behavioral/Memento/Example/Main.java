// Runnable example of the Memento pattern.
public class Main {

    public static void main(String[] args) {
        TextEditor editor = new TextEditor();
        History history = new History();

        // Save a snapshot before each change.
        history.push(editor.save());
        editor.type("Hello");
        history.push(editor.save());
        editor.type(", world");
        history.push(editor.save());
        editor.type("!!!");
        System.out.println("Text: " + editor.getText());

        // Undo: restore the latest snapshot each time.
        while (!history.isEmpty()) {
            editor.restore(history.pop());
            System.out.println("Undo -> \"" + editor.getText() + "\"");
        }
    }
}
