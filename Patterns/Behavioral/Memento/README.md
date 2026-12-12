# Memento

## What is Memento?
The Memento design pattern is a behavioral design pattern that saves an object's state in a separate object (the memento) so you can restore it later, without exposing the object's inner details.

Instead of the history code reading and copying the private fields of `TextEditor`, the editor makes its own snapshot with `save()` and takes it back with `restore(snapshot)`. The history only keeps the snapshots.

## When to use it
- You need undo, rollback or "go back to a saved point".
- You want to save and restore state without breaking encapsulation (without making private fields public).
- A direct copy of the state would reveal details that other classes should not know.

## Real-life example: undo in a text editor
Imagine a small text editor. The user types "Hello", then ", world", then "!!!", and wants to undo step by step.

If the undo code lives outside the editor, it must read the editor's private `text`. If the editor later gets more fields (cursor, font), every outside class that copies the state must change too. If the editor makes them public, anyone can edit them.

With the pattern, `TextEditor` (the originator) builds an `EditorSnapshot` (the memento) from its own state with `save()`. `History` (the caretaker) puts each snapshot on a stack. It never looks inside, and it cannot, because the snapshot's field is private to the editor. To undo, the client pops the latest snapshot and gives it back with `editor.restore(snapshot)`.

Later, the editor gets a cursor position. You add one field to the snapshot and to `save()` and `restore()`. `History` and `Main` stay the same.

## Structure
![Memento class structure](Diagrams/ClassStructure.png)
- Blue is the originator, orange is the memento and green is the caretaker. `TextEditor` creates the snapshots and restores from them, and `History` only keeps them.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Originator (`TextEditor`)**
   - The object whose state is saved.
   - `save()` creates a memento from its state, and `restore(snapshot)` reads one back.
2. **Memento (`EditorSnapshot`)**
   - A frozen copy of the state.
   - It is a nested class with a private field, so only `TextEditor` can read it. The caretaker sees an opaque object.
3. **Caretaker (`History`)**
   - Keeps the snapshots in a stack and hands them back.
   - It never reads or changes what is inside.
4. **Client (`Main`)**
   - Decides when to save (before each change) and when to undo.

## Example
- [`Example/TextEditor.java`](Example/TextEditor.java): the originator, with the nested `EditorSnapshot` memento.
- [`Example/History.java`](Example/History.java): the caretaker, a stack of snapshots.
- [`Example/Main.java`](Example/Main.java): types three times, saving before each change, then undoes all the way back.

Output:
```
Text: Hello, world!!!
Undo -> "Hello, world"
Undo -> "Hello"
Undo -> ""
```

## Types of Memento
The idea is always "save the state in an object that only the owner can open". There are two common ways to build the memento. The code in `Example/` uses type 1.

### 1. Nested class memento
```java
public class TextEditor {
    private String text = "";

    public EditorSnapshot save() { return new EditorSnapshot(text); }
    public void restore(EditorSnapshot s) { this.text = s.text; }

    public static class EditorSnapshot {
        private final String text;                       // private, but TextEditor can read it
        private EditorSnapshot(String text) { this.text = text; }
    }
}
```
**Explanation**
- The memento is nested inside the originator. Java lets the outer class read its private fields, and nobody else can. This is the style in `Example/`.

**Advantages:** strong encapsulation, with no extra interface needed.

**Disadvantages:** the memento is tied to one originator class.

**Use case:** most undo features.

### 2. Narrow interface memento
```java
public interface Snapshot {
    String name();                          // the caretaker sees only this
}

// inside TextEditor
private class EditorSnapshot implements Snapshot {
    private final String text;
    EditorSnapshot(String text) { this.text = text; }
    public String name() { return "snapshot"; }
}
```
**Explanation**
- The caretaker holds the memento through a small public interface, and the originator casts it back to its own class to read the state.

**Advantages:** the caretaker can show harmless info (a name or a time) without touching the state.

**Disadvantages:** the originator needs a cast, which can fail at run time.

**Use case:** history lists that show labels, like "Saved at 10:30".

### Comparison summary
| Type | Who can read the state? | What the caretaker sees | Best use case |
|---|---|---|---|
| 1. Nested class | Only the originator | An opaque object | Plain undo |
| 2. Narrow interface | Only the originator | A small safe interface | History lists with labels |

## Benefits
- It keeps encapsulation: the state is saved and restored without exposing private fields.
- The originator stays simple, because the history is kept by someone else (Single Responsibility Principle).
- Undo and rollback become easy.
- A snapshot is a normal object that you can store in a list, a stack or a file.

## Limitations
- Do not use it when the state is tiny and public, or when you never need to go back.
- **Memory cost.** Every snapshot is a full copy of the state. Many snapshots of a big object use a lot of memory. Limit the history size, or store only the changes.
- **Deep copies.** If the state holds mutable objects (a list), the snapshot must copy them, or later changes will also change the snapshot.
- **Hidden cost for the caretaker.** It cannot see how big a snapshot is, so it cannot decide well what to drop.
- Do not confuse it with Command: Memento saves the state to return to, while Command saves the action and its `undo()`.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | The undo code is either inside `TextEditor` (mixing editing with history), or outside it, reading the editor's private state. | `TextEditor` only creates and restores a snapshot. `History` only keeps the snapshots. Neither does the other's job. |

The main thing Memento protects is **encapsulation**: without it you must make `text` public, or let other classes read it. That is not one of the principles in this repo, so it is not in the table. The row above is the closest match, and it is a judgement call.

## Key notes
- **The key line:** "the object saves its own state in a sealed box, and someone else keeps the box".
- **Look-alikes:** Command can also give undo, by reversing the action. Memento undoes by restoring a saved state, which is better when the action is hard to reverse. They are often used together. Prototype also copies an object, but to create a new one, not to go back.
- **Real-world examples:** undo in editors and drawing tools, game save points, database transactions and rollback, "restore previous version" features, browser form state.
- **In an interview:** show the history class reading the editor's private fields, then say "the editor should make the snapshot itself, and the history should only keep it". Good fits in LLD problems: text editor undo, chess and board game move history, ATM and wallet rollback, game save and load.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
