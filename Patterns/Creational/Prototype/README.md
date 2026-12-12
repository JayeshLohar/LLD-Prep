# Prototype

## What is Prototype?
The Prototype design pattern is a creational design pattern that allows you to clone existing objects instead of creating new ones from scratch. Then you change only what is different.

Instead of calling `new Document(...)` and setting every field again, you call `template.copy()`. The caller does not need to know the class or its fields.

## When to use it
- Creating an object is costly (database or API calls, heavy computation), and a copy is cheaper.
- You need many similar objects with slight variations (copies of a template `Document`).
- You want to create a copy without knowing its exact class.

## Real-life example: weekly report templates
Imagine a company where every team writes a weekly report. A report has a title, a body, a style (font and size) and a list of tags. Setting all of that up from nothing for every team is long.

So the company keeps one ready template, "Weekly report", in a `DocumentRegistry`. When Team A needs a report, it asks the registry for a copy. Then it changes only the title, the font size and one tag. Team B does the same with its own copy.

The template is never touched. Each team gets its own separate `Document`, with its own `Style` and its own tag list. This is called a deep copy (explained below).

Later, the company adds a "Monthly report" template. You write one new `Document`, register it with a name, and ask for copies. No other code changes.

Without the pattern, every team would call `new Document(...)` and repeat all the setup. And any code that only knows the `Prototype` interface could not create a document at all, because it cannot call `new Document()`.

## Structure
![Prototype class structure](Diagrams/ClassStructure.png)
- Blue is the client, orange is the registry and green are the prototypes. The client asks the registry for a name, and the registry returns a copy of the stored prototype. `Style` also implements `Prototype<Style>` (not drawn, to keep the picture clear).

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Prototype (`Prototype<T>`)**
   - The interface with one method, `copy()`.
   - Any class that implements it knows how to make a copy of itself.
2. **Concrete prototypes (`Document`, `Style`)**
   - The classes that really do the copy.
   - `Document` copies its `Style` and its tag list too, so nothing is shared with the original.
3. **Registry (`DocumentRegistry`, optional)**
   - Stores ready-made templates by name.
   - Always hands out a copy, never the stored template.
4. **Client (`Main`)**
   - Asks the registry for a copy, then changes only the parts that should be different.

## Example
- [`Example/Prototype.java`](Example/Prototype.java): the interface with `copy()`.
- [`Example/Style.java`](Example/Style.java): a small mutable object that is copied too.
- [`Example/Document.java`](Example/Document.java): the main prototype, with a copy constructor that makes a deep copy.
- [`Example/DocumentRegistry.java`](Example/DocumentRegistry.java): stores templates by name and returns copies.
- [`Example/Main.java`](Example/Main.java): makes two documents from one template and shows the template is unchanged.

Output:
```
Weekly report | Summary goes here | Georgia 12pt | tags: [report]
Team A report | Summary goes here | Georgia 16pt | tags: [report, team-a]
Team B report | Shipped the new login | Georgia 12pt | tags: [report]
```
The first line is the template. It still has 12pt and one tag, even after Team A changed its own copy.

## Types of copying
The pattern is "copy an existing object", but there are several ways to do the copy. The code in `Example/` uses type 3 (a copy constructor), type 4 (a `copy()` method on an interface) and type 6 (a registry).

**Two words used below:**
- **Shallow copy:** copies the object, but its inner objects (lists, other objects) are **shared** with the original. Changing one changes the other.
- **Deep copy:** copies the object **and** everything inside it. The copy and the original are fully separate.

### 1. Shallow copy with `Object.clone()`
```java
import java.util.ArrayList;
import java.util.List;

public class ShallowShape implements Cloneable {
    String color;
    List<String> tags = new ArrayList<>();

    @Override
    public ShallowShape clone() {
        try {
            return (ShallowShape) super.clone();    // the `tags` list is SHARED with the original
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
// copy.tags.add("new") also changes original.tags
```
**Explanation**
- Implement `Cloneable` and call `super.clone()`. The default is a shallow copy.

**Advantages:** one line, and fast.

**Disadvantages:** shared inner objects cause quiet bugs.

**Use case:** every field is immutable (numbers, `String`).

### 2. Deep copy with `clone()`
```java
import java.util.ArrayList;
import java.util.List;

public class DeepShape implements Cloneable {
    String color;
    List<String> tags = new ArrayList<>();

    @Override
    public DeepShape clone() {
        try {
            DeepShape copy = (DeepShape) super.clone();
            copy.tags = new ArrayList<>(tags);      // a new list, so nothing is shared
            return copy;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError(e);
        }
    }
}
```
**Explanation**
- Override `clone()` and copy every mutable inner object yourself.

**Advantages:** a real, separate copy.

**Disadvantages:** `Cloneable` is awkward. `clone()` is `protected` in `Object`, it throws a checked exception, and it skips constructors. Most teams avoid it.

**Use case:** old code that already uses `Cloneable`.

### 3. Copy constructor (used in `Example/Document.java`)
```java
public class Point {
    private final int x;
    private final int y;

    public Point(int x, int y) { this.x = x; this.y = y; }

    public Point(Point other) {              // the copy constructor
        this(other.x, other.y);
    }
}
// Point b = new Point(a);
```
**Explanation**
- A constructor that takes another object of the same class and copies its fields.

**Advantages:** plain Java, no `Cloneable`, you control exactly what is copied, and fields can stay `final`.

**Disadvantages:** the caller must know the exact class. It cannot copy through an interface (use type 4 for that).

**Use case:** the class is known, and you want simple Java.

### 4. A `copy()` method on an interface (used in `Example/Prototype.java`)
```java
public interface Prototype<T> {
    T copy();
}

public class Circle implements Prototype<Circle> {
    private final int radius;

    public Circle(int radius) { this.radius = radius; }

    @Override
    public Circle copy() {
        return new Circle(radius);
    }
}
```
**Explanation**
- The object copies itself through an interface, so the caller does not need to know the class.

**Advantages:** works through the interface, which is the whole point of the pattern.

**Disadvantages:** every class must remember to implement it, and to update it when fields are added.

**Use case:** the caller only knows the interface.

### 5. Deep copy through serialization
```java
import java.io.*;

public class DeepCopier {
    @SuppressWarnings("unchecked")
    public static <T extends Serializable> T deepCopy(T original) {
        try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
                out.writeObject(original);
            }
            try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
                return (T) in.readObject();
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Could not copy", e);
        }
    }
}
```
**Explanation**
- Write the object to bytes and read it back. This copies the whole object graph without code for each field.

**Advantages:** copies deep object graphs (even with cycles) with no per-field code.

**Disadvantages:** slow, every class in the graph must be `Serializable`, and `transient` fields are lost. A JSON library (copy as JSON) is a similar trick.

**Use case:** a large object graph where speed does not matter.

### 6. Prototype registry (used in `Example/DocumentRegistry.java`)
```java
import java.util.HashMap;
import java.util.Map;

public class ShapeRegistry {
    private final Map<String, Circle> prototypes = new HashMap<>();

    public void register(String name, Circle prototype) {
        prototypes.put(name, prototype);
    }

    public Circle create(String name) {
        return prototypes.get(name).copy();      // never return the stored one
    }
}
```
**Explanation**
- A map of ready-made prototypes by name. The client asks for a name and gets a **copy**.

**Advantages:** presets (templates, default settings) in one place.

**Disadvantages:** if you return the stored prototype instead of a copy, one change spoils it for everyone.

**Use case:** you keep named templates or presets.

### Comparison summary

| Type | Copy depth | Works through an interface? | Best use case |
|---|---|---|---|
| 1. `clone()` shallow | Shallow | ❌ No | All fields are immutable |
| 2. `clone()` deep | Deep | ❌ No | Old code that already uses `Cloneable` |
| 3. Copy constructor | You choose | ❌ No | The class is known, and you want simple Java |
| 4. `copy()` on an interface | You choose | ✅ Yes | The caller only knows the interface |
| 5. Serialization | Deep | ❌ No | A large object graph, and speed does not matter |
| 6. Registry | Same as the copy method it calls | ✅ Yes | You keep named templates or presets |

## Benefits
- Cheaper than building an object from nothing when setup is slow or long.
- Makes many similar objects easy: copy, then change only what is different.
- The caller does not depend on the concrete class.
- A registry keeps all presets (templates, default settings) in one place.

## Limitations
- Do not use it when the object is small and simple. A plain `new` is clearer.
- It does not work well when the object holds things that cannot be copied, such as open files, sockets or threads.
- If the object graph has many cycles, a deep copy is hard to get right.
- **Shallow or deep.** A shallow copy shares the inner objects, so changing a list or a style in the copy also changes the original. Copy every mutable inner object, as `Document` does with `style` and `tags`.
- **Java's `clone()` is tricky.** `Cloneable` has no `clone()` method of its own, the default is shallow, and it throws a checked exception. Most teams prefer a copy constructor or a `copy()` method, as in the example.
- **Do not hand out the stored prototype.** The registry returns a copy each time. If it returned the original, one caller could change the template for everyone.
- **Every new field must be added to the copy code.** It is easy to forget, and the bug is silent.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [DRY](../../../Principles/DryKissYagni/DRY/) | Every team calls `new Document(...)` and repeats the same setup of title, body, `Style` and tags. | The template is set up once in `DocumentRegistry`. Each team asks for a copy and changes only what is different. |
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | Code that only knows the `Prototype` interface cannot make a `Document`, because it cannot call `new Document()`. It has to name the concrete class. | Such code calls `copy()` on the `Prototype` and gets a new object without naming its class. |

## Key notes
- **Real-world examples:** `Object.clone()` and `Cloneable` in Java, copy constructors such as `new ArrayList<>(other)` and `new HashMap<>(other)`, Spring's `prototype` bean scope (a new bean for each request), and "Duplicate" buttons in editors (duplicate a slide, a spreadsheet row or a shape).
- **Prototype vs other creational patterns:** Factory Method and Abstract Factory create from nothing, using classes. Prototype creates from an existing object.
- **In an interview:** start with the reason: "copying a ready object is cheaper or simpler than building a new one". Always say "shallow or deep?" out loud, because this is the main thing interviewers check. Say that you prefer a copy constructor or `copy()` over `Cloneable`, and give the reason.
- **Good fits in an LLD round:** game units, document or email templates, and default configurations.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
