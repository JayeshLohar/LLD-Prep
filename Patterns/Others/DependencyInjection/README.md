# Dependency Injection

## What is Dependency Injection?
The Dependency Injection design pattern is a common design pattern where an object gets the other objects it needs (its dependencies) from outside, instead of creating them itself.

Instead of `NotificationService` writing `new EmailSender()` inside its own code, you pass a `MessageSender` to its constructor: `new NotificationService(new EmailSender())`.

## When to use it
- A class uses another class (a sender, a database, a payment gateway) and you may want to swap it.
- You want to test a class with a fake instead of the real thing.
- You want the class to depend on an interface, not on a concrete class.

## Real-life example: sending notifications
`NotificationService` tells customers that their order has shipped. At first it sends emails, so inside it writes `new EmailSender()`.

Then the shop also wants SMS. The service is now tied to `EmailSender`. To switch, you must edit the service. To test it, you must send real emails.

With the pattern, `NotificationService` only knows the `MessageSender` interface. It does not create the sender. The code that builds the program (`Main`) creates a sender and hands it over: `new NotificationService(new SmsSender())`. In a test, `Main` hands over a `FakeSender` that sends nothing and only remembers the last message.

Later, the shop adds WhatsApp. You write one `WhatsAppSender`. `NotificationService` does not change.

## Structure
![Dependency Injection class structure](Diagrams/ClassStructure.png)
- Orange is the interface, green are the implementations, blue is the client and purple is the injector. `NotificationService` depends on `MessageSender`, and `Main` creates the objects and injects them.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Dependency interface (`MessageSender`)**
   - Says what the client needs, not how it is done.
2. **Implementations (`EmailSender`, `SmsSender`, `FakeSender`)**
   - Real and fake versions of the dependency.
3. **Client (`NotificationService`)**
   - Uses the dependency through the interface. It never calls `new` on it.
4. **Injector (`Main`)**
   - Creates the objects and passes the dependency in.
   - It is the one place that wires everything. This is often called the composition root.

## Example
- [`Example/MessageSender.java`](Example/MessageSender.java): the dependency interface.
- [`Example/EmailSender.java`](Example/EmailSender.java), [`SmsSender.java`](Example/SmsSender.java): the real senders.
- [`Example/FakeSender.java`](Example/FakeSender.java): a fake for tests.
- [`Example/NotificationService.java`](Example/NotificationService.java): the client, with constructor injection.
- [`Example/Main.java`](Example/Main.java): wires the service with each sender.

Output:
```
Email to asha@example.com: Your order has shipped
SMS to +1-555-0100: Your order has shipped
---
Fake received -> test-user: Your order has shipped
```

## Types of Dependency Injection
The idea is always "the dependency comes from outside". There are three common ways to pass it in. The code in `Example/` uses type 1.

### 1. Constructor injection
```java
public class NotificationService {
    private final MessageSender sender;

    public NotificationService(MessageSender sender) {
        this.sender = sender;
    }
}
```
**Explanation**
- The dependency is a constructor parameter. This is the style in `Example/`.

**Advantages:** the object is always ready to use, the field can be `final`, and a missing dependency is caught at once.

**Disadvantages:** a class with many dependencies gets a long constructor.

**Use case:** required dependencies. This is the default choice.

### 2. Setter injection
```java
public class NotificationService {
    private MessageSender sender;

    public void setSender(MessageSender sender) {
        this.sender = sender;
    }
}
```
**Explanation**
- The dependency is set after the object is created.

**Advantages:** good for optional dependencies, and you can change it later.

**Disadvantages:** the object can be used before the setter is called, and the field cannot be `final`.

**Use case:** optional or changeable dependencies.

### 3. Method (parameter) injection
```java
public void orderShipped(String customer, MessageSender sender) {
    sender.send(customer, "Your order has shipped");
}
```
**Explanation**
- The dependency is passed to the one method that needs it.

**Advantages:** the object holds no state, and each call can use a different dependency.

**Disadvantages:** the caller must pass it every time.

**Use case:** a dependency that changes on every call.

### Comparison summary
| Type | Where is it passed? | Can the field be `final`? | Best use case |
|---|---|---|---|
| 1. Constructor | Constructor | ✅ Yes | Required dependencies (default) |
| 2. Setter | Setter method | ❌ No | Optional or changeable dependencies |
| 3. Method | Method parameter | ❌ Not stored | A different dependency per call |

## Benefits
- The class depends on an interface, not on a concrete class (Dependency Inversion Principle).
- You can swap an implementation without editing the client (Open/Closed Principle).
- Tests are easy: inject a fake or a mock.
- The dependencies are visible in the constructor, so the class is easier to understand.

## Limitations
- Do not use it for everything. A simple value or a tiny helper does not need an interface and an injector.
- **More wiring code.** Someone must create and connect all the objects, and in a big program this grows.
- **Can hide errors until run time.** With a DI framework, a missing or wrong dependency may only fail when the program starts.
- **Constructors can grow.** Many parameters often mean the class does too much (a hint to split it).
- Do not confuse it with Dependency Inversion: DIP is the principle ("depend on interfaces"), and DI is a way to supply the object so you can follow it.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | `NotificationService` writes `new EmailSender()` itself, so the service depends on a concrete class. | It depends on the `MessageSender` interface, and `Main` supplies the real object. |
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | Adding SMS or WhatsApp means editing `NotificationService`. | You write `SmsSender` or `WhatsAppSender` and pass it in. `NotificationService` is not edited. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | The service has two jobs: tell customers, and decide how to build its own sender. | `Main` does the wiring, and the service only sends the notification. |

Without injection you also cannot put a `FakeSender` in a test, because the service always builds the real one.

## Key notes
- **The key line:** "don't create your dependencies, receive them".
- **Look-alikes:** Factory Method and Abstract Factory also decide which object is created, but the class asks the factory itself. With DI, the object arrives from outside. A Service Locator is the opposite: the class goes and fetches its dependency, which hides what it needs.
- **Real-world examples:** Spring (`@Autowired`, constructor injection), Google Guice, Dagger, Jakarta CDI. All of them build the object graph for you.
- **In an interview:** you do not need a framework. Say "I pass the dependency in through the constructor", and show a fake used in a test. Good fits in LLD problems: payment gateways, notification channels, repositories, and anything you want to test or swap.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
