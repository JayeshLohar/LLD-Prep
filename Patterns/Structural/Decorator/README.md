# Decorator

## What is Decorator?
The Decorator design pattern is a structural design pattern that adds new behavior to an object by wrapping it in another object that has the same interface. You can stack as many wrappers as you like, in any order, without changing the original class.

Instead of writing a new class for each mix, like `EmailAndSmsNotifier`, you write `new SmsDecorator(new EmailNotifier())`.

## When to use it
- You want to add features to an object (SMS, Slack, an "URGENT" mark around an `EmailNotifier`) in many combinations.
- One subclass for every combination would create too many classes.
- You want to add or remove a feature while the program runs.

## Real-life example: a notification app
Imagine an app that sends "Order shipped". At first it only sends an email, so it uses `EmailNotifier`.

Then some users also want an SMS, some want a Slack message, and some want both. For payment problems, the message must also start with "URGENT:".

Each feature is a small wrapper (`SmsDecorator`, `SlackDecorator`, `UrgentDecorator`). You build the notifier you need by wrapping one around another. Every wrapper is still a `Notifier`, so the code that calls `send()` does not change.

Later, the company adds WhatsApp. You write one new class, `WhatsAppDecorator`. All the old classes stay the same, and you can use the new one in any mix.

Without the pattern, you would need a subclass for every mix (`EmailAndSmsNotifier`, `EmailAndSlackNotifier`, `EmailSmsAndSlackNotifier` and so on). The number of classes explodes. Also, a subclass is fixed when you write the code, so you cannot add or remove a feature while the program runs.

## Structure
![Decorator class structure](Diagrams/ClassStructure.png)
- Orange is the shared interface, blue is the basic object and green are the decorators. Every decorator is a `Notifier` and also holds a `Notifier`, so a decorator can wrap the basic object or another decorator.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Component (`Notifier`)**
   - The interface for the basic object and for the decorators.
   - It has one method: `send(message)`.
2. **Concrete component (`EmailNotifier`)**
   - The basic object that does the core work.
   - Every stack starts from it.
3. **Base decorator (`NotifierDecorator`)**
   - Implements `Notifier` and also holds a `Notifier` (the wrapped one).
   - By default, it passes each call on to the wrapped object.
4. **Concrete decorators (`SmsDecorator`, `SlackDecorator`, `UrgentDecorator`)**
   - Each one adds one behavior before or after the call, or changes the data.
5. **Client (`Main`)**
   - Builds the stack by wrapping, and uses it through the `Notifier` interface.

## Example
- [`Example/Notifier.java`](Example/Notifier.java): the component interface.
- [`Example/EmailNotifier.java`](Example/EmailNotifier.java): the basic notifier.
- [`Example/NotifierDecorator.java`](Example/NotifierDecorator.java): the base decorator.
- [`Example/SmsDecorator.java`](Example/SmsDecorator.java), [`SlackDecorator.java`](Example/SlackDecorator.java), [`UrgentDecorator.java`](Example/UrgentDecorator.java): the concrete decorators.
- [`Example/Main.java`](Example/Main.java): sends the same message through a plain notifier and through two different stacks.

Output:
```
Email: Order shipped
---
Email: Order shipped
SMS: Order shipped
Slack: Order shipped
---
Email: URGENT: Payment failed
SMS: URGENT: Payment failed
Slack: URGENT: Payment failed
```

## Types of Decorator
The idea is always "wrap an object that has the same interface". There are two common styles in Java. The code in `Example/` uses type 1.

### 1. Class-based Decorator (the GoF version)
```java
public abstract class NotifierDecorator implements Notifier {
    protected final Notifier wrapped;

    protected NotifierDecorator(Notifier wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public void send(String message) {
        wrapped.send(message);                           // by default, pass it on
    }
}

public class UrgentDecorator extends NotifierDecorator {
    public UrgentDecorator(Notifier wrapped) { super(wrapped); }

    @Override
    public void send(String message) {
        super.send("URGENT: " + message);                // change the message, then pass it on
    }
}
// Notifier notifier = new UrgentDecorator(new SmsDecorator(new EmailNotifier()));
```
**Explanation**
- An abstract decorator implements the interface and holds the wrapped object.
- Each concrete decorator extends it and adds one behavior. This is the style in `Example/`.

**Advantages:** each decorator is a named class that can have its own fields and state. It is easy to test alone.

**Disadvantages:** many small classes.

**Use case:** several methods, or a decorator that holds data.

### 2. Functional (lambda) Decorator
```java
import java.util.function.UnaryOperator;

public class FunctionalDecorators {
    public static UnaryOperator<Notifier> urgent() {
        return wrapped -> message -> wrapped.send("URGENT: " + message);
    }

    public static UnaryOperator<Notifier> logged() {
        return wrapped -> message -> {
            System.out.println("[log] sending: " + message);
            wrapped.send(message);
        };
    }
}
// Notifier notifier = FunctionalDecorators.logged()
//         .apply(FunctionalDecorators.urgent().apply(new EmailNotifier()));
```
**Explanation**
- If the interface has one method, a decorator can be a function that takes a `Notifier` and returns a new one. You need no class for each feature.
- The same idea is used in Java's standard library: `Function.andThen(...)` and `Comparator.reversed()` wrap an existing function in a new one.

**Advantages:** very short, and easy to combine.

**Disadvantages:** only for single-method interfaces. A decorator that needs its own state is easier to write as a class.

**Use case:** small, quick wrappers such as logging or formatting.

### Comparison summary

| Type | Works with | Can keep its own state easily? | Best use case |
|---|---|---|---|
| 1. Class-based | Any interface | ✅ Yes | Several methods, or a decorator that holds data |
| 2. Functional | One-method interfaces | ❌ Not easily | Small, quick wrappers (logging, formatting) |

## Benefits
- You add features without changing the original class (Open/Closed Principle).
- Each feature lives in its own small class (Single Responsibility Principle).
- You can mix features in any combination, and change them while the program runs.
- It prefers composition (holding an object) over inheritance (extending a class).

## Limitations
- Do not use it when there is only one fixed feature. A subclass or a plain method is simpler.
- **Order matters.** The outermost decorator runs first. In the example, `UrgentDecorator` on the outside marks the message for every channel. On the inside, it would mark it for email only.
- **Many small classes.** Each feature is a class, and a deep stack is hard to read and to debug.
- **Identity problems.** A decorated object is not the same object as the original. Do not compare them with `==`, and do not rely on the concrete class, because `instanceof` checks stop working.
- **Hard to remove one layer** from the middle of a stack. Build the stack again instead.
- Do not confuse it with inheritance: a decorator wraps an object at run time, it does not extend a class at compile time.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | A new channel such as WhatsApp means editing `EmailNotifier`, or writing yet another combined subclass. | You write one new decorator (for example `WhatsAppDecorator`). The old classes stay as they are. |
| [Composition over Inheritance](../../../Principles/CompositionOverInheritance/) | Using inheritance for each mix gives `EmailAndSmsNotifier`, `EmailAndSlackNotifier`, `EmailSmsAndSlackNotifier` and so on. The classes explode, and the mix is fixed when you write the code. | You wrap objects at run time: `new UrgentDecorator(new SmsDecorator(new EmailNotifier()))`. Any mix needs no new class. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | One big notifier class would hold email, SMS, Slack and the "URGENT" mark behind flags, so it changes for many reasons. | `EmailNotifier`, `SmsDecorator`, `SlackDecorator` and `UrgentDecorator` each do one thing. |

## Key notes
- **The key line:** "a decorator is-a and has-a the same interface".
- **Look-alikes:** Decorator adds behavior and keeps the same interface. Adapter changes the interface. Proxy keeps the same interface and controls access. Composite holds many children, while Decorator wraps exactly one.
- **Real-world examples:** Java I/O (`new BufferedReader(new InputStreamReader(new FileInputStream(file)))`), `Collections.unmodifiableList(...)` and `Collections.synchronizedList(...)`, servlet filters and middleware chains that add logging, security or caching around a handler.
- **In an interview:** show the class explosion first, then show the stack: "each feature is a wrapper, and wrappers combine freely". Good fits in LLD problems: notification channels, price and discount rules, caching and logging layers.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
