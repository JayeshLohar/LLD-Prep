# Flyweight

## What is Flyweight?
The Flyweight design pattern is a structural design pattern that saves memory by sharing the parts that are the same across many objects. Each object keeps only the small part that is different.

Instead of every `Tree` storing its own name, colour and texture, each tree keeps only its position and points to a shared `TreeType`.

## When to use it
- A program needs a huge number of similar objects (10,004 `Tree` objects in a `Forest`).
- Most of their data repeats (the name, colour and texture in a shared `TreeType`).
- Memory is a real problem.

## Real-life example: a forest in a game
Imagine a game that draws a forest with ten thousand trees. There are only two kinds of tree: Oak and Pine. Every Oak is "green, rough". Every Pine is "dark green, needles". The only thing that is different for each tree is where it stands.

If every `Tree` stored its own name, colour and texture, the game would keep the same text ten thousand times. Memory would run out.

With Flyweight, `TreeTypeFactory` creates `Oak` once and `Pine` once. Each `Tree` keeps only its position (`x` and `y`) and a link to its shared `TreeType`. In the example, 10,004 trees use only 2 `TreeType` objects.

Later, the game adds Birch trees. You only add a new kind of tree, and the factory creates one `TreeType` for it. The `Tree` and `Forest` classes do not change.

## Structure
![Flyweight class structure](Diagrams/ClassStructure.png)
- Blue is the client, green is the context (the unique data) and orange is the flyweight and its factory (the shared data). A `Tree` keeps only its position and points to a shared `TreeType`. The factory creates each `TreeType` once and gives it out again and again.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Flyweight (`TreeType`)**
   - Holds the shared data: name, colour and texture. This is called the "intrinsic" state (the part that is the same for many objects).
   - It must be immutable (it never changes after it is created), so sharing is safe.
2. **Flyweight factory (`TreeTypeFactory`)**
   - Keeps a cache (a map of things already made).
   - Returns an existing `TreeType` when one matches. Creates a new one only when it is missing.
3. **Context (`Tree`)**
   - Holds the data that is unique to each object: the position. This is called the "extrinsic" state (the part that is different for each object).
   - Also holds a link to a flyweight.
4. **Client (`Forest`)**
   - Asks the factory for the shared types and builds the trees.

## Example
- [`Example/TreeType.java`](Example/TreeType.java): the flyweight (name, colour and texture, never changed).
- [`Example/TreeTypeFactory.java`](Example/TreeTypeFactory.java): the cache that creates each type once.
- [`Example/Tree.java`](Example/Tree.java): the context (position plus a reference to the shared type).
- [`Example/Forest.java`](Example/Forest.java): plants the trees and draws them.
- [`Example/Main.java`](Example/Main.java): plants 10,004 trees and shows that only 2 `TreeType` objects were created.

Output:
```
Draw Oak (green, rough) at (1, 2)
Draw Oak (green, rough) at (5, 8)
Draw Pine (dark green, needles) at (9, 3)
Draw Pine (dark green, needles) at (4, 7)
Trees: 10004
Tree types created: 2
```

## Types of Flyweight
The GoF book names two kinds of flyweight object, and there are two common ways to keep the cache. The code in `Example/` uses shared flyweights with a strong cache.

### 1. Shared flyweight (the usual one)
`TreeType` in `Example/` is this kind. There is no extra code to show, because it is the example itself.

**Explanation**
- The object is immutable and is **shared** by many clients.
- Only one copy exists for each combination of values.

**Advantages:** big memory saving, and it is safe to share because it never changes.

**Disadvantages:** you must split each object into a shared part and a unique part.

**Use case:** the normal case, with many similar objects.

### 2. Unshared flyweight
This kind has no code in the example, because you rarely write it by hand.

**Explanation**
- The GoF book also allows a flyweight class whose objects are **not shared**. They have the same interface but hold their own full state.
- This happens when a tree structure (see Composite) has some shared leaves and some one-off nodes, and both must look the same to the client.

**Advantages:** shared and one-off objects can be used through one interface.

**Disadvantages:** no memory saving for the unshared objects, and it is rare in real code.

**Use case:** a tree of objects that mixes shared and one-off nodes.

### 3. Strong cache (used in `Example/TreeTypeFactory.java`)
```java
private final Map<String, TreeType> cache = new HashMap<>();

public TreeType getTreeType(String name, String color, String texture) {
    String key = name + "|" + color + "|" + texture;
    return cache.computeIfAbsent(key, k -> new TreeType(name, color, texture));
}
```
**Explanation**
- A normal `HashMap` that keeps every flyweight forever.

**Advantages:** simple, and the lookups are fast.

**Disadvantages:** nothing is ever removed. If the number of types grows without limit, memory grows too.

**Use case:** a small, fixed number of types.

### 4. Weak cache
```java
import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.Map;

public class WeakTreeTypeFactory {
    private final Map<String, WeakReference<TreeType>> cache = new HashMap<>();

    public synchronized TreeType getTreeType(String name, String color, String texture) {
        String key = name + "|" + color + "|" + texture;
        WeakReference<TreeType> ref = cache.get(key);
        TreeType type = (ref == null) ? null : ref.get();
        if (type == null) {                                   // never made, or already collected
            type = new TreeType(name, color, texture);
            cache.put(key, new WeakReference<>(type));
        }
        return type;
    }
}
```
**Explanation**
- The factory holds each flyweight with a `WeakReference`. This is a link that does not stop the garbage collector (the part of Java that frees unused memory) from removing the object.
- When no tree uses a type any more, the garbage collector may remove it.

**Advantages:** unused flyweights free their memory by themselves.

**Disadvantages:** more code, and an object can be re-created if it was collected. The dead keys also stay in the map until you clear them.

**Use case:** many types, and many of them stop being used.

### Flyweights you already use in Java
```java
Integer a = Integer.valueOf(100);
Integer b = Integer.valueOf(100);
System.out.println(a == b);       // true: values from -128 to 127 are cached and shared

Integer c = Integer.valueOf(1000);
Integer d = Integer.valueOf(1000);
System.out.println(c == d);       // false: outside the cache, so two objects

String s1 = "hello";
String s2 = "hello";
System.out.println(s1 == s2);     // true: the string pool shares equal literals
```
Java already shares small `Integer` values and equal string literals. This is also why you must compare these objects with `equals()`, never `==`.

### Comparison summary

| Type | Shared? | Memory freed when unused? | Best use case |
|---|---|---|---|
| 1. Shared flyweight | ✅ Yes | ⚠️ Depends on the cache | The normal case |
| 2. Unshared flyweight | ❌ No | ✅ Yes | A tree that needs shared and one-off nodes with one interface |
| 3. Strong cache | ✅ Yes | ❌ No | A small, fixed number of types |
| 4. Weak cache | ✅ Yes | ✅ Yes (when the garbage collector runs) | Many types, and many of them stop being used |

## Benefits
- Saves a lot of memory when there are many similar objects.
- The shared data exists only once, so it is easy to keep correct.
- The client code can still treat each object as a normal object.

## Limitations
- **Shared state must not change.** If one tree could change the colour of its `TreeType`, every tree of that type would change. Make the flyweight immutable.
- **More complex code.** You split each object in two (shared and unique data), and the code that used to read one object now reads two.
- **Time versus memory.** You save memory but may spend a little more time on the cache lookup, or on passing the unique data to every call.
- **Choose the split with care.** Only data that really repeats should be shared. Sharing data that is mostly unique brings no gain.
- **The cache keeps flyweights alive.** For a very large or changing set of types, decide when to remove old ones.
- Do not use it when there are only a few objects. The extra classes and the cache are not worth it (KISS, YAGNI).
- Do not use it when memory is not a real problem. Measure first.
- The program must not need to tell the shared objects apart by identity.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [DRY](../../../Principles/DryKissYagni/DRY/) | Every `Tree` would store its own name, colour and texture, so the same data is repeated 10,004 times in memory. | The shared data is stored once in a `TreeType`. Each `Tree` keeps only its position and a link. |

Flyweight is mainly a memory pattern. No SOLID principle breaks in a clear way without it, so the DRY row is a loose fit: it is about repeated data, not repeated code.

## Key notes
- **Two key words:** **intrinsic** state is shared and stored in the flyweight. **Extrinsic** state is unique and is stored in the context or passed in.
- **The factory guarantees sharing.** The flyweight must be immutable, and the client should never call `new TreeType(...)` itself.
- **Compare with other patterns:** Singleton gives one object for a whole class, while Flyweight gives one object for each distinct value. Prototype copies objects, while Flyweight shares them. Object Pool reuses objects one user at a time, while a flyweight is shared by many users at once.
- **Real-world examples:**
  - `Integer.valueOf(...)` and `String` interning
  - Characters in a text editor: one glyph object for each letter, with only the position stored per character
  - Game worlds: one model for each kind of tree, rock or enemy, placed thousands of times
  - Map tiles and icons in a user interface
- **In an interview:** start with the numbers: "10,000 trees, but only 2 tree types in memory". It is less common in LLD problems. Mention it when memory is the concern, for example a text editor with millions of characters.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
