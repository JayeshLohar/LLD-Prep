# Dependency Inversion Principle (DIP)

## What is it?
The Dependency Inversion Principle says high-level code should not depend on low-level code. Both should depend on an interface.

In simple words: depend on "what it does" (an interface), not on "how it does it" (a concrete class).

## When to apply it
- You see `new ConcreteClass()` inside business logic.
- You want to swap one detail for another (email for SMS, one database for another) without editing the important class.
- You cannot test a class without a real email server, database or network.

## Real-life example
An order app has a `NotificationService` that tells customers "Your order has shipped". Inside, it creates an `EmailSender` with `new` and calls it.

Now the business wants SMS. And the team wants to test the service without sending a real email. Both mean editing `NotificationService`, an important class, because it is tied to one detail.

After the refactor, `NotificationService` depends on the `MessageSender` interface. The real sender is given from outside through the constructor (this is called dependency injection). `EmailSender`, `SmsSender` and a fake sender for tests all work, and the service never changes.

## Violation
File: [`Violation.java`](Violation.java)
- `NotificationService` creates an `EmailSender` itself with `new`.
- To send SMS, or to test without sending a real email, you must edit `NotificationService`.
- The important class is tied to one detail.

Output:
```
Email: Your order has shipped
```
It only knows how to send email.

## Refactored
File: [`Refactored.java`](Refactored.java)
- `NotificationService` depends on the `MessageSender` interface.
- The real sender is given from outside through the constructor. This is called dependency injection.
- `EmailSender`, `SmsSender` and a test fake all work without changing the service.

Output:
```
Email: Your order has shipped
SMS: Your order has shipped
Fake: test
```
The same `NotificationService` sent through email, through SMS, and through a fake used in a test.

## Benefits
- You can change or replace the low-level part (email to SMS) without touching the high-level part.
- You can pass a fake in unit tests instead of a real email server or database.
- The business logic stays clean and does not know about technical details.

## Limitations
- Do not add an interface for everything. Use it where the implementation can really change or needs a fake in tests.
- It adds an interface and a place where objects are wired together (the constructor call).
- For a small program with one fixed detail, a plain class is simpler.

## Key notes
- Do not mix up three terms: DIP is the principle, dependency injection is a technique to follow it, and an IoC container (like Spring) is a tool that does the injection for you.
- A warning sign: `new ConcreteClass()` inside business logic.
- Why "inversion"? Normally the high-level code points down to the low-level code. Here both point to the interface, so the arrow is flipped.
- Do not add an interface for everything. Use it where the implementation can really change or needs a fake in tests.
