# Composition over Inheritance

## What is it?
The rule says: when you want to reuse behavior, prefer "has a" over "is a".

- **Inheritance** means "is a": a `RubberDuck` is a `Duck`, so it gets everything `Duck` has.
- **Composition** means "has a": a `Duck` has a way of flying and a way of quacking, and it hands that work to them.

## When to apply it
- A child class inherits methods it cannot honor, so it throws an error or does nothing.
- Behavior varies in several ways (fly, quack, swim) and you would need a subclass for every mix.
- You want to change a behavior while the program is running.

## Real-life example
A game has a `Duck` base class that can swim, quack and fly. `MallardDuck` is fine. But `RubberDuck` and `DecoyDuck` cannot fly, so they override `fly()` and throw an error. That breaks what callers expect from a `Duck`.

Then the game wants a `RocketDuck` that flies with a rocket. That is yet another subclass. And a duck can never change how it flies, because the behavior is fixed when you write the code.

After the refactor, `Duck` no longer decides how to fly or quack. It holds a `FlyBehavior` and a `QuackBehavior` and calls them. Each behavior is a small class: `FlyWithWings`, `FlyWithRocket`, `NoFly`, `LoudQuack`, `Squeak` and `Silent`. A new behavior is a new small class, and `setFlyBehavior(...)` can change how a duck flies while the game runs.

## Violation
File: [`Violation.java`](Violation.java)
- `Duck` is the parent class. It can swim, quack and fly.
- `RubberDuck` and `DecoyDuck` cannot fly, but they inherit `fly()` anyway. So they override it and throw an error. This breaks what callers expect from a `Duck`.
- A new kind of duck, like `RocketDuck`, needs yet another subclass.
- Behavior is fixed when you write the code. You cannot change it later.

Output:
```
Flying
Flying with a rocket
Broken contract: Rubber ducks can't fly
```
The last line is the broken promise: a `RubberDuck` is a `Duck`, but it cannot do what a `Duck` does.

## Refactored
File: [`Refactored.java`](Refactored.java)
- `Duck` no longer decides how to fly or quack. It holds a `FlyBehavior` and a `QuackBehavior` and calls them.
- Each behavior is a small class: `FlyWithWings`, `NoFly`, `Squeak`, and so on.
- A new behavior is just a new small class. No new `Duck` subclass is needed.
- `setFlyBehavior(...)` lets you change how a duck flies while the program is running.

Output:
```
Flying with wings
Flying with a rocket
```
`rubber.fly()` and `decoy.quack()` print nothing and throw no error. The last line shows the rubber duck's behavior changed at run time.

## Benefits
- A class only gets the behavior it needs, not every method of a parent.
- A change in one behavior does not break the other ducks.
- You can swap behavior while the program runs, and test each part on its own.
- No explosion of subclasses when behavior varies in many ways.

## Limitations
- This is a "prefer", not a "never". Inheritance is fine when the child truly is a parent and can do everything the parent does.
- You write more small classes and have to pass them in (usually through the constructor).

## Key notes
- A warning sign for bad inheritance: a child that throws `UnsupportedOperationException` or overrides a method to do nothing.
- This is the Strategy pattern. Decorator is another pattern built on composition.
- The cost: you write more small classes and have to pass them in (usually through the constructor).
- Real Java example: `Collections.sort(list, comparator)`. The sorting logic is passed in, not inherited.
