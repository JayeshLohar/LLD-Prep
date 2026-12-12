# Null Object

## What is Null Object?
The Null Object design pattern is a common design pattern that replaces a `null` reference with a real object that does nothing. It has the same interface as the real objects, so the caller never has to check for `null`.

Instead of writing `if (logger != null) logger.log(...)` everywhere, you pass a `NullLogger` that implements `Logger` and does nothing, and always call `logger.log(...)`.

## When to use it
- A dependency is optional (a logger, a listener, a discount), and "no dependency" should simply mean "do nothing".
- You see the same `if (x != null)` check repeated in many places.
- You want to avoid `NullPointerException` from a forgotten check.

## Real-life example: an optional logger
`OrderService` places orders and writes log lines while it works. In production a `ConsoleLogger` is used. In some places, such as a quick script or a test, nobody wants logs.

Without the pattern, `OrderService` receives `null` for "no logger", so every log call needs a check: `if (logger != null) logger.log(...)`. One forgotten check is a `NullPointerException`.

With the pattern, `OrderService` always gets a `Logger`. For "no logging" you pass a `NullLogger`, a real `Logger` whose `log()` is empty. `OrderService` calls `logger.log(...)` the same way in both cases and has no `if`.

Later, the app adds a `FileLogger`. You write one class. `OrderService` and `NullLogger` stay the same.

## Structure
![Null Object class structure](Diagrams/ClassStructure.png)
- Orange is the shared interface, green are the real object and the null object and blue is the client. `NullLogger` implements `Logger` just like `ConsoleLogger`, so the client cannot tell them apart.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Abstraction (`Logger`)**
   - The interface the client uses.
2. **Real object (`ConsoleLogger`)**
   - Does the real work.
3. **Null object (`NullLogger`)**
   - Implements the same interface and does nothing (or returns a safe default).
4. **Client (`OrderService`)**
   - Calls the interface and never checks for `null`.

## Example
- [`Example/Logger.java`](Example/Logger.java): the interface.
- [`Example/ConsoleLogger.java`](Example/ConsoleLogger.java): the real logger.
- [`Example/NullLogger.java`](Example/NullLogger.java): the null object.
- [`Example/OrderService.java`](Example/OrderService.java): the client, with no null checks.
- [`Example/Main.java`](Example/Main.java): runs the same service with each logger.

Output:
```
LOG: Placing order for Laptop
Order placed: Laptop
LOG: Order done
---
Order placed: Phone
```

## Types of Null Object
The idea is always "a do-nothing object with the same interface". There are two common styles in Java. The code in `Example/` uses type 1.

### 1. Null object class
```java
public class NullLogger implements Logger {
    @Override
    public void log(String message) { }       // does nothing
}
// new OrderService(new NullLogger());
```
**Explanation**
- A named class that implements the interface with empty or default behavior. This is the style in `Example/`.

**Advantages:** clear name, can be reused, and easy to find.

**Disadvantages:** one more class, and one per interface.

**Use case:** an interface used in many places.

### 2. Shared constant or lambda
```java
public interface Logger {
    void log(String message);

    Logger NONE = message -> { };              // one shared do-nothing instance
}
// new OrderService(Logger.NONE);
```
**Explanation**
- The interface has a single method, so a lambda can be the null object. You keep one shared instance, because it has no state.

**Advantages:** very short, and no extra class.

**Disadvantages:** less obvious than a named class, and it only works for one-method interfaces.

**Use case:** small functional interfaces.

### Comparison summary
| Type | Extra class? | Works with | Best use case |
|---|---|---|---|
| 1. Null object class | ✅ Yes | Any interface | Interfaces used in many places |
| 2. Shared lambda or constant | ❌ No | One-method interfaces | Small, simple do-nothing behavior |

## Benefits
- No repeated `null` checks, so the client code is shorter and cleaner.
- Fewer `NullPointerException` bugs.
- "No object" becomes a normal object, with its own behavior (Polymorphism).
- The null object has no state, so one shared instance can be used everywhere.

## Limitations
- Do not use it when `null` really means an error. A null object hides the problem, and a missing logger is fine, but a missing payment gateway should fail loudly.
- **It can hide bugs.** If a real object was expected, silently doing nothing is hard to notice.
- **Not every method has a safe default.** A method that must return an object (like `findUser`) needs a default result, which can be unclear.
- **Extra class** for every interface that needs one.
- **Callers cannot tell** that they got a null object, unless you add a method like `isNull()` (which brings back the checks).

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [DRY](../../../Principles/DryKissYagni/DRY/) | Every log call in `OrderService` repeats `if (logger != null) logger.log(...)`. | `OrderService` calls `logger.log(...)` and the check is not written anywhere. |
| [KISS](../../../Principles/DryKissYagni/KISS/) | The code is full of `if` branches that have nothing to do with ordering. | `OrderService` has one straight path with no branches for "no logger". |

## Key notes
- **The key line:** "instead of null, pass an object that does nothing".
- **Look-alikes:** Null Object is often a Strategy that does nothing. `Optional` also avoids `null`, but it makes the caller handle "empty", while a null object makes "empty" behave normally. A Proxy controls access, but a null object only stands in for nothing.
- **Real-world examples:** `Collections.emptyList()`, `Optional.empty()` (a related idea), a "no-op" logger such as SLF4J's `NOPLogger`, `InputStream.nullInputStream()` (Java 11).
- **In an interview:** show the `if (x != null)` repeated in many places, then replace the `null` with a do-nothing object: "the caller no longer needs to know whether there is a real one". Good fits in LLD problems: optional listeners and loggers, "no discount", "no notification", an empty player or empty cell.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
