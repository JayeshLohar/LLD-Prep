# Visitor

## What is Visitor?
The Visitor design pattern is a behavioral design pattern that lets you add a new operation to a group of classes without changing those classes. You put the operation in a separate object (the visitor), and each class lets the visitor in through an `accept(...)` method.

Instead of adding `area()`, then `perimeter()`, then `draw()` to `Circle` and `Rectangle` one by one, you write an `AreaVisitor` and a `PerimeterVisitor`. The shapes never change.

## When to use it
- You have a stable set of classes (`Circle`, `Rectangle`) and you keep adding new operations on them.
- The operations are not really part of the class (for example exporting, reporting or tax calculation) and you do not want to fill the classes with them.
- Each class needs a different piece of code for the same operation.

## Real-life example: operations on shapes
A drawing app has two shapes: `Circle` and `Rectangle`. First someone needs the area. Then the perimeter. Then an export to XML, then a price for printing.

Without the pattern, each request means opening `Circle` and `Rectangle` and adding another method. The shape classes grow, and they mix shape data with unrelated jobs.

With the pattern, each operation is a visitor class. `ShapeVisitor` has one `visit(...)` method for each kind of shape. `AreaVisitor` and `PerimeterVisitor` implement it. Each shape has a one-line `accept(visitor)` method that calls `visitor.visit(this)`.

When `shape.accept(area)` runs, Java first picks the shape's `accept`, and that calls the matching `visit(Circle)` or `visit(Rectangle)`. This is called **double dispatch**: the code that runs depends on both the shape and the visitor.

Later, the app needs an export to XML. You write one new class, `XmlExportVisitor`. `Circle` and `Rectangle` stay the same.

## Structure
![Visitor class structure](Diagrams/ClassStructure.png)
- Orange are the two interfaces, green are the elements (the shapes) and blue are the concrete visitors. Each shape implements `Shape`, and calls `visit(this)` on the visitor it receives.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Element (`Shape`)**
   - The interface for the classes that can be visited.
   - It has one method: `accept(visitor)`.
2. **Concrete elements (`Circle`, `Rectangle`)**
   - Each one implements `accept` with one line: `visitor.visit(this)`.
   - They expose their data with getters, so a visitor can read it.
3. **Visitor (`ShapeVisitor`)**
   - The interface with one `visit(...)` method for each concrete element.
4. **Concrete visitors (`AreaVisitor`, `PerimeterVisitor`)**
   - Each one is one operation, written for every kind of shape.
5. **Client (`Main`)**
   - Creates the shapes and the visitors, and calls `shape.accept(visitor)`.

## Example
- [`Example/Shape.java`](Example/Shape.java): the element interface.
- [`Example/ShapeVisitor.java`](Example/ShapeVisitor.java): the visitor interface.
- [`Example/Circle.java`](Example/Circle.java), [`Rectangle.java`](Example/Rectangle.java): the concrete elements.
- [`Example/AreaVisitor.java`](Example/AreaVisitor.java), [`PerimeterVisitor.java`](Example/PerimeterVisitor.java): the concrete visitors.
- [`Example/Main.java`](Example/Main.java): runs both visitors over the same two shapes.

Output:
```
Circle area: 3.141592653589793
Rectangle area: 6.0
---
Circle perimeter: 6.283185307179586
Rectangle perimeter: 10.0
```

## Types of Visitor
The idea is always "the operation lives outside the classes, and `accept` lets it in". There are two common styles in Java. The code in `Example/` uses type 1.

### 1. Classic Visitor with overloaded `visit(...)` (the GoF version)
```java
public interface ShapeVisitor {
    void visit(Circle circle);
    void visit(Rectangle rectangle);
}

public class Circle implements Shape {
    @Override
    public void accept(ShapeVisitor visitor) {
        visitor.visit(this);       // "this" is a Circle, so visit(Circle) is chosen
    }
}
```
**Explanation**
- The visitor has one overloaded method per element type. This is the style in `Example/`.

**Advantages:** the compiler checks that every visitor handles every shape.

**Disadvantages:** adding a new shape means adding a method to every visitor.

**Use case:** a stable set of element classes and a growing set of operations.

### 2. Visitor that returns a result
```java
public interface ShapeVisitor<R> {
    R visit(Circle circle);
    R visit(Rectangle rectangle);
}

public interface Shape {
    <R> R accept(ShapeVisitor<R> visitor);
}
// double area = shape.accept(new AreaVisitor());
```
**Explanation**
- The visitor and `accept` use a generic return type, so the visitor can give a value back instead of printing it.

**Advantages:** results can be used directly, and visitors do not need to keep state to collect them.

**Disadvantages:** more generics in the code, which is harder to read.

**Use case:** visitors that calculate a value, such as a price or a total.

### Comparison summary
| Type | Visitor returns a value? | Complexity | Best use case |
|---|---|---|---|
| 1. Classic `void` | ❌ No (prints or keeps state) | Low | Simple operations, reports |
| 2. Generic result | ✅ Yes | Medium | Calculations used by other code |

## Benefits
- You add a new operation without changing the element classes (Open/Closed Principle).
- Each operation lives in one class, with all of its shape-specific code together (Single Responsibility Principle).
- The shape classes stay small and are not mixed with unrelated jobs.
- A visitor can keep state while it walks over many elements (for example a running total).

## Limitations
- Do not use it when the set of element classes changes often. A new `Triangle` means a new method in every visitor.
- **It breaks encapsulation a little.** Elements must expose their data (getters) so visitors can read it.
- **Hard to follow.** Double dispatch is confusing the first time, and the flow jumps between `accept` and `visit`.
- **Extra code.** Every element needs an `accept` method, even when it is only one line.
- **Not a fit for a growing hierarchy.** It works well in one direction only: easy to add operations, hard to add element types.
- Do not confuse it with Strategy: Strategy swaps one algorithm inside an object, while Visitor runs an operation across many different classes.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | `Circle` and `Rectangle` gain `area()`, `perimeter()`, `toXml()` and so on. The shape classes mix shape data with unrelated jobs. | Each job is its own visitor (`AreaVisitor`, `PerimeterVisitor`). The shapes only hold data and `accept(...)`. |
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) (for new operations only) | Each new operation means opening every shape class and adding a method. | A new operation is a new visitor class, for example `XmlExportVisitor`. `Circle` and `Rectangle` are not edited. |

Visitor trades one kind of change for the other. Adding a **new shape** (say `Triangle`) means adding a `visit(Triangle)` method to `ShapeVisitor` and to every visitor, so OCP does not hold on that side. Use Visitor when the shapes are stable and the operations keep changing.

## Key notes
- **The key line:** "`accept` calls `visitor.visit(this)`, and that is how the right method is chosen: double dispatch".
- **Look-alikes:** Strategy picks one algorithm for one object. Iterator walks a collection, and a visitor is often used with it to act on each item. Composite and Visitor work well together: a visitor walks a tree of different node types.
- **Real-world examples:** compilers walking a syntax tree, `java.nio.file.FileVisitor` with `Files.walkFileTree(...)`, `javax.lang.model` element visitors, tax or discount rules applied to different product types.
- **In an interview:** show new methods being added to every shape again and again, then move each operation into a visitor: "the shapes stay closed, and new operations are new classes". Mention the trade-off: it is hard to add new shapes. Good fits in LLD problems: file systems (size, search), shopping carts (tax per item type) and expression trees.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
