# Liskov Substitution Principle (LSP)

## What is it?
The Liskov Substitution Principle says that if a class `B` extends class `A`, you should be able to use `B` anywhere you use `A`, and nothing breaks.

In simple words: a child must keep every promise its parent made.

## When to apply it
- A child class throws `UnsupportedOperationException`, or overrides a method to do nothing.
- The code that uses the parent type has to check "which child is this?" (for example with `instanceof`).
- A child changes how the parent's methods behave, so a caller gets a surprise.

## Real-life example
A drawing app has a `Rectangle` class. A rectangle promises that width and height change on their own: set the width to 5 and the height to 4, and the area is 20.

Someone adds `Square extends Rectangle`. In maths a square is a rectangle, so it looks right. But a `Square` must keep both sides equal, so setting the height also changes the width. The method `resizeAndPrint` sets width 5 and height 4 and expects area 20. With a `Square` it gets 16, and nothing warns you until the program runs.

After the refactor, `Rectangle` and `Square` do not extend each other. Both implement `Shape`, which only promises `area()`. Both can keep that promise, so either one can be used wherever a `Shape` is needed.

## Violation
File: [`Violation.java`](Violation.java)
- `Square extends Rectangle`. In maths a square is a rectangle, so it looks right.
- But `Rectangle` promises that width and height change on their own. `Square` changes both together.
- `resizeAndPrint` sets width 5 and height 4 and expects area 20. With a `Square` it gets 16.

Output:
```
Expected 20, got 20
Expected 20, got 16
```
The second line is the broken promise: the same code gives a different result when a `Square` is used.

## Refactored
File: [`Refactored.java`](Refactored.java)
- `Rectangle` and `Square` do not extend each other. Both implement `Shape`, which only promises `area()`.
- Both can keep that promise, so either can be used wherever a `Shape` is needed.
- Both are immutable (they cannot change after creation), so no setter can break the rules.

Output:
```
Area: 20
Area: 16
```
Both areas are correct, because each shape only promises what it can keep.

## Benefits
- Code that uses the parent type does not need to check "which child is this?".
- Bugs from a child breaking the parent's rules are avoided. Without LSP they only show up at run time and are hard to find.
- It tells you when inheritance is the wrong tool.

## Limitations
- The compiler cannot check it. You have to think about behavior, not only about types.
- Fixing a violation often means changing the design (a shared interface, or composition instead of inheritance), which costs time.
- "Is-a" in real life or in maths is not enough. Do not stop at "a square is a rectangle".

## Key notes
- The classic Rectangle/Square example is asked a lot. "Is-a" in real life is not always "is-a" in code. What matters is behavior.
- Warning signs: a child that throws `UnsupportedOperationException`, does nothing in an override, or needs an `instanceof` check by the caller.
- A child may do more than its parent, but it must not require more or promise less.
- When LSP fails, change the design: use a shared interface, or use composition instead (see Composition over Inheritance).
