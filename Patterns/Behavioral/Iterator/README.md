# Iterator

## What is Iterator?
The Iterator design pattern is a behavioral design pattern that lets you walk through the items of a collection one by one, without knowing how the collection is built inside.

Instead of the client reaching into `Playlist` and reading its inner list by index, it asks the playlist for an `Iterator` and calls `hasNext()` and `next()`.

## When to use it
- You want to loop over a collection without showing its inner structure (list, array, tree, graph).
- You want one way to loop over many kinds of collections.
- You want more than one loop over the same collection at the same time.

## Real-life example: a music playlist
A `Playlist` keeps its songs in a list inside. The client wants to play every song in order.

Without the pattern, the client needs to know that songs are in a list, and loop with an index. If the playlist later stores songs in a tree or loads them from a database, every loop in the client breaks.

With the pattern, `Playlist` gives out an iterator with `createIterator()`. The client only uses `hasNext()` and `next()` from the `Iterator` interface. Each iterator keeps its own `position`, so two iterators on the same playlist do not disturb each other. In `Main`, `first` reads two songs and `second` still starts from the beginning.

Later, the app adds a shuffled order. You write a `ShuffleIterator` and return it from the collection. The client loop stays the same.

## Structure
![Iterator class structure](Diagrams/ClassStructure.png)
- Orange are the two interfaces and green are the concrete classes. `Playlist` creates a `PlaylistIterator`, and each one implements its interface.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Iterator (`Iterator`)**
   - The interface for walking: `hasNext()` and `next()`.
2. **Concrete iterator (`PlaylistIterator`)**
   - Knows how to walk this collection, and keeps the current `position`.
3. **Collection (`IterableCollection`)**
   - The interface for a collection that can give out an iterator: `createIterator()`.
4. **Concrete collection (`Playlist`)**
   - Stores the songs and returns a new `PlaylistIterator`.
5. **Client (`Main`)**
   - Uses only the two interfaces to loop.

## Example
- [`Example/Iterator.java`](Example/Iterator.java): the iterator interface.
- [`Example/IterableCollection.java`](Example/IterableCollection.java): the collection interface.
- [`Example/Playlist.java`](Example/Playlist.java): the concrete collection, with its iterator as a private inner class.
- [`Example/Main.java`](Example/Main.java): loops over the playlist, then uses two iterators at once.

Output:
```
Playing Song A
Playing Song B
Playing Song C
---
first:  Song A
first:  Song B
second: Song A
```

## Types of Iterator
The idea is always "a separate object walks the collection". There are two common styles in Java. The code in `Example/` uses type 1.

### 1. External iterator (the GoF version)
```java
Iterator<String> it = playlist.createIterator();
while (it.hasNext()) {
    System.out.println(it.next());           // the client controls the loop
}
```
**Explanation**
- The client calls `hasNext()` and `next()` itself. This is the style in `Example/`.

**Advantages:** the client controls the loop, so it can stop early, skip items or walk two collections together.

**Disadvantages:** more code for the client, and the iterator must keep its own position.

**Use case:** most loops, and any case where you need to pause or stop.

### 2. Internal iterator (the collection loops)
```java
public void forEach(Consumer<String> action) {
    for (String song : songs) {
        action.accept(song);                 // the collection controls the loop
    }
}
// playlist.forEach(song -> System.out.println("Playing " + song));
```
**Explanation**
- The collection runs the loop and calls your code for each item.

**Advantages:** short, and the collection can loop in the best way (for example in parallel).

**Disadvantages:** the client cannot pause, skip or stop easily, and cannot walk two collections together.

**Use case:** simple "do this for every item" work.

### Comparison summary
| Type | Who controls the loop? | Can stop or pause? | Best use case |
|---|---|---|---|
| 1. External | The client | ✅ Yes | Control, early exit, two walks at once |
| 2. Internal | The collection | ❌ Not easily | Simple "for each" work |

## Benefits
- The collection's inner structure stays hidden (encapsulation).
- Each way of walking is its own class (Single Responsibility Principle).
- You can add a new way of walking (reverse, shuffle, filtered) without changing the collection or the client (Open/Closed Principle).
- Several iterators can walk the same collection at the same time, each with its own position.

## Limitations
- Do not use it for a simple array or list when a plain `for` loop is enough.
- **Extra classes.** A small collection may not be worth a separate iterator class.
- **Changes during a loop.** If the collection is changed while an iterator is walking it, the result is unclear. Java's own iterators throw `ConcurrentModificationException`. The example's iterator does not check for this.
- **Less direct than an index.** Reaching the n-th item with an iterator means calling `next()` n times.
- **Not thread-safe by default.** Two threads sharing one iterator can skip or repeat items.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | `Playlist` has to store the songs and also hold the walking logic (the current position, what comes next). Or every client keeps its own index. | `Playlist` only stores songs. `PlaylistIterator` owns the position and the walk. |
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | A new order (reverse, shuffle) means editing `Playlist`, or editing every loop in the clients. | You write a new iterator class and return it from `createIterator()`. `Playlist` and the client loops stay the same. |
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | The client loops over the playlist's inner list by index, so it depends on how the songs are stored. If the list becomes a tree, every loop breaks. | The client depends only on the `Iterator` interface (`hasNext()` and `next()`), not on the storage. |

## Key notes
- **The key line:** "walk a collection through a separate object, without knowing how it is stored".
- **Look-alikes:** Composite is often walked with an Iterator (for example a tree). Visitor also goes over items, but it adds an operation to each item, while Iterator only gives you the items. Factory Method is used inside `createIterator()`.
- **Real-world examples:** `java.util.Iterator` and `Iterable` (the for-each loop works on anything that gives an `Iterator`), `ResultSet.next()` for database rows, `Scanner`, streams.
- **In an interview:** say that in Java you almost never write this by hand, because you implement `Iterable<T>` and the for-each loop works. Show it for a custom collection (a tree, a paged list, a playlist). Good fits in LLD problems: playlists, library catalogues, paged results, board games that walk cells.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
