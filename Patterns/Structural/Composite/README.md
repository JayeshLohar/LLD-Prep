# Composite

## What is Composite?
The Composite design pattern is a structural design pattern that lets you treat one object and a group of objects in the same way. The objects are arranged in a tree: a group can hold single items and other groups.

Instead of checking "is this a `File` or a `Folder`?" and writing loops, you call `getSizeInKb()` on any `FileSystemItem`. A `Folder` adds up its children by itself.

## When to use it
- Your data is a tree (folders and files, menus, shapes in a drawing).
- You want to run the same operation on one item or on a whole group, such as `getSizeInKb()`.
- You do not want the client to check whether it has a single item or a group.

## Real-life example: files and folders
Imagine a project folder on your computer. It holds a `src` folder, a `docs` folder and a `README.md` file. The `src` folder holds two Java files, and `docs` holds one PDF.

You want to print the whole project as a tree, and you want to know how big it is. A `File` knows its own size. A `Folder` adds up the sizes of everything inside it, and those can be files or other folders.

The client does not care which is which. It calls the same method (`getSizeInKb()` or `print()`) on a file, on a folder, or on a folder full of folders, and it just works.

Later, someone adds a new kind of item, such as a `Shortcut`. You write one new class that follows `FileSystemItem`. `Folder` and the client do not change.

Without the pattern, the client would use a conditional to check whether each item is a file or a folder, and write its own loops. That code gets longer and changes every time a new kind of item appears.

## Structure
![Composite class structure](Diagrams/ClassStructure.png)
- Orange is the shared interface, blue is the single item (leaf) and green is the group (composite). The group holds a list of the shared interface type, so its children can be leaves or other groups.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Component (`FileSystemItem`)**
   - The interface that both single items and groups follow.
   - It says what every item can do: `getName()`, `getSizeInKb()` and `print()`.
2. **Leaf (`File`)**
   - A single item with no children.
   - It does the real work itself, for example it returns its own size.
3. **Composite (`Folder`)**
   - Holds a list of children. Each child can be a `File` or another `Folder`.
   - It does its work by asking each child to do it, then combining the results (it adds up the sizes).
4. **Client (`Main`)**
   - Uses the component interface.
   - It does not care whether it holds a leaf or a composite.

## Example
- [`Example/FileSystemItem.java`](Example/FileSystemItem.java): the component interface.
- [`Example/File.java`](Example/File.java): the leaf.
- [`Example/Folder.java`](Example/Folder.java): the composite. It adds up the sizes of its children and prints itself with its children indented.
- [`Example/Main.java`](Example/Main.java): builds a small tree and prints it, then reads the size of a folder and of a single file with the same call.

Output:
```
project/ (127 KB)
  src/ (6 KB)
    Main.java (4 KB)
    Util.java (2 KB)
  docs/ (120 KB)
    guide.pdf (120 KB)
  README.md (1 KB)
Size of docs: 120 KB
Size of one file: 7 KB
```

## Types of Composite
There are two ways to design the shared interface. They differ in where `add()` and `remove()` live. The code in `Example/` uses type 2 (the **safe** way).

### 1. Transparent Composite
```java
public interface TransparentItem {
    String getName();
    int getSizeInKb();

    default void add(TransparentItem item) {
        throw new UnsupportedOperationException("A file cannot hold children");
    }
}

public class TransparentFile implements TransparentItem {
    private final String name;
    private final int sizeInKb;

    public TransparentFile(String name, int sizeInKb) {
        this.name = name;
        this.sizeInKb = sizeInKb;
    }

    @Override public String getName()   { return name; }
    @Override public int getSizeInKb()  { return sizeInKb; }
}

public class TransparentFolder implements TransparentItem {
    private final String name;
    private final java.util.List<TransparentItem> children = new java.util.ArrayList<>();

    public TransparentFolder(String name) { this.name = name; }

    @Override public String getName() { return name; }

    @Override
    public void add(TransparentItem item) {
        children.add(item);
    }

    @Override
    public int getSizeInKb() {
        int total = 0;
        for (TransparentItem child : children) {
            total += child.getSizeInKb();
        }
        return total;
    }
}
```
**Explanation**
- `add()` and `remove()` are on the shared interface, so **every** item has them.
- The client treats leaves and groups exactly the same. A leaf cannot hold children, so it refuses.

**Advantages:** the client never needs to check the type or cast. Every item looks the same.

**Disadvantages:** not type-safe. A call like `file.add(x)` compiles and then fails at run time. It also breaks the Interface Segregation Principle (a class should not get methods it cannot use), because a leaf gets `add()`.

**Use case:** the client builds and changes trees through the interface only, for example a UI toolkit where every widget can have children.

### 2. Safe Composite (used in `Example/`)
```java
public interface FileSystemItem {
    String getName();
    int getSizeInKb();
    void print(String indent);
}

public class Folder implements FileSystemItem {
    // ...
    public void add(FileSystemItem item) { children.add(item); }   // only here
}
```
**Explanation**
- `add()` and `remove()` live **only on the group** class (`Folder`).
- The shared interface (`FileSystemItem`) has only the operations every item can do.

**Advantages:** type-safe. `file.add(x)` does not compile, and a leaf has no useless methods.

**Disadvantages:** to add children, the client must know it holds a `Folder`, so it sometimes needs a type check or a cast.

**Use case:** most Java code. This is the default choice.

### Comparison summary

| Type | Where is `add()`? | Safe at compile time? | Client treats all items the same? |
|---|---|---|---|
| 1. Transparent | On the shared interface | ❌ No (fails at run time) | ✅ Fully |
| 2. Safe | On the group class only | ✅ Yes | ⚠️ For the shared operations only |

## Benefits
- The client code is simple. It uses one interface for single items and groups.
- Adding a new kind of item is easy: write a new class that follows the interface (Open/Closed Principle).
- A group's answer is built from its children's answers, at any depth.

## Limitations
- Do not use it when the structure is flat, not a tree. A plain list is simpler.
- Do not use it when leaves and groups are very different and share almost no operations.
- It is hard to set strict rules about what a group may hold, because the shared interface makes it easy to add anything anywhere.
- **Loops in the tree.** A folder that contains itself, directly or deeper, makes the recursion run forever. Check for it when you add children.
- **Slow totals.** The size of a big tree is calculated again on every call. Cache it if it is used often, and clear the cache when something changes.
- Getting a child's parent needs extra code (a `parent` field). The example does not need it.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | The client would check `if (item is a File) ... else (it is a Folder)`. A new kind of item, like a `Shortcut`, means editing that check everywhere. | A new item is one class that follows `FileSystemItem`. The client and `Folder` are not edited. |
| [DRY](../../../Principles/DryKissYagni/DRY/) | Every client that needs a size or a print writes its own loop over folders and files. | The loop lives once, inside `Folder`. Clients just call `getSizeInKb()` or `print()`. |

## Key notes
- **The key sentence:** "a folder is a file system item, and it also holds file system items". The composite calls the same method on each child, which is recursion (a method that calls itself on smaller parts).
- **Look-alikes:** Decorator has the same shape, but it holds one child and adds behavior. Composite holds many children and combines results. Iterator and Visitor are often used to walk a composite tree.
- **Real-world examples:** a file system, GUI toolkits (a `Panel` holds buttons, labels and other panels, like Swing `JComponent` and Android `ViewGroup`), HTML and XML elements, menus with sub-menus, org charts and bill-of-material lists.
- **In an interview:** draw the tree first. Typical LLD problems: in-memory file system, spreadsheet cells, comment threads and menu systems.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
