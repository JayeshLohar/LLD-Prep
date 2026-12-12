# Mediator

## What is Mediator?
The Mediator design pattern is a behavioral design pattern that puts all the talking between a group of objects into one object (the mediator). The objects stop talking to each other directly and talk only to the mediator.

Instead of every `User` keeping a reference to every other `User`, each `User` knows only the `ChatRoom`. A user calls `mediator.send(...)`, and the `ChatRoom` decides who gets the message.

## When to use it
- Many objects talk to each other, and the web of links between them is hard to follow.
- An object is hard to reuse because it is tied to many others.
- The rules of "who talks to whom" should live in one place, so they are easy to change.

## Real-life example: a chat room
Imagine a chat with three users: Asha, Ben and Chen. If each user kept a list of the others, adding a fourth user would mean updating every list. With ten users, there are ninety links, and every `User` class needs to know how to reach all the others.

With the pattern, each `User` holds one reference only: the `ChatMediator`. When Asha calls `send("Hello all")`, the `User` passes it to the mediator. `ChatRoom` loops over its users and calls `receive(...)` on everyone except the sender.

A new user joins by calling `addUser(...)` through the mediator. No other user changes. If the rules change (for example "muted users get nothing" or "private messages"), you change only `ChatRoom`.

## Structure
![Mediator class structure](Diagrams/ClassStructure.png)
- Orange is the mediator interface, green is the concrete mediator and blue is the colleague. `User` holds the `ChatMediator`, and `ChatRoom` holds the list of users.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Mediator (`ChatMediator`)**
   - The interface the colleagues use to talk: `addUser`, `send`.
2. **Concrete mediator (`ChatRoom`)**
   - Knows all the colleagues, and holds the rules for passing messages between them.
3. **Colleague (`User`)**
   - An object that takes part in the conversation.
   - It knows only the mediator, never the other colleagues.
4. **Client (`Main`)**
   - Creates the mediator and the users, and starts the talk.

## Example
- [`Example/ChatMediator.java`](Example/ChatMediator.java): the mediator interface.
- [`Example/ChatRoom.java`](Example/ChatRoom.java): the concrete mediator.
- [`Example/User.java`](Example/User.java): the colleague.
- [`Example/Main.java`](Example/Main.java): three users talk through one room.

Output:
```
Asha sends: Hello all
  Ben got "Hello all" from Asha
  Chen got "Hello all" from Asha
---
Ben sends: Hi Asha
  Asha got "Hi Asha" from Ben
  Chen got "Hi Asha" from Ben
```

## Types of Mediator
The idea is always "colleagues talk only through one object". There are two common ways the colleagues reach it. The code in `Example/` uses type 1.

### 1. Colleague calls the mediator
```java
public void send(String message) {
    mediator.send(message, this);      // the colleague asks the mediator to pass it on
}
```
**Explanation**
- The colleague holds the mediator and calls it directly. This is the style in `Example/`.

**Advantages:** simple and easy to follow.

**Disadvantages:** the colleague knows the mediator interface, so it is tied to it.

**Use case:** chat rooms, form fields that react to each other, air traffic control.

### 2. Colleagues send events (a notify method)
```java
public interface Mediator {
    void notify(Object sender, String event);     // one method for every event
}

// inside a button
mediator.notify(this, "clicked");
```
**Explanation**
- Colleagues send an event name to the mediator, and the mediator decides what to do with it.

**Advantages:** one small interface, and colleagues are easy to reuse in other mediators.

**Disadvantages:** event names are strings, so mistakes are not caught by the compiler, and the mediator can grow into a big `if / else`.

**Use case:** UI dialogs, where many controls react to one another.

### Comparison summary
| Type | How does the colleague reach the mediator? | Type-safe? | Best use case |
|---|---|---|---|
| 1. Direct call | Method such as `send(...)` | ✅ Yes | Chat rooms, coordinators |
| 2. Event notify | `notify(sender, event)` | ❌ Not with string events | UI dialogs with many controls |

## Benefits
- The colleagues are loosely coupled: a `User` does not know the other users.
- The rules of the conversation are in one place (Single Responsibility Principle).
- You can add a new colleague or change the rules without touching the others (Open/Closed Principle).
- It replaces many-to-many links with simple one-to-many links.

## Limitations
- Do not use it when only two objects talk to each other. A direct call is simpler.
- **The mediator can become a "god object".** All the logic collects in one class, and it can grow large and hard to maintain.
- **A single point of failure.** If the mediator has a bug, every conversation is affected.
- **Hidden flow.** To see who talks to whom, you must read the mediator, not the colleagues.
- Do not confuse it with Observer: Observer is one subject telling many listeners, while Mediator coordinates two-way talk between many objects.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | Each `User` also holds the routing rules: who gets a message, and who is skipped. | `User` only sends and receives. `ChatRoom` is the one place with the routing rules. |
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | Each `User` holds references to the other concrete `User` objects, so every user is tied to every other user. | A `User` depends only on the `ChatMediator` interface. It never sees the other users. |

## Key notes
- **The key line:** "objects do not talk to each other, they talk to the mediator".
- **Look-alikes:** Observer is a one-way broadcast from one subject, and the observers do not know each other either. Mediator is the central point for two-way talk among many. Facade simplifies access to a subsystem, but the subsystem does not know the facade. In Mediator, the colleagues do know the mediator.
- **Real-world examples:** an air traffic control tower, a chat room, `java.util.Timer` coordinating tasks, `ExecutorService` coordinating threads and tasks, MVC controllers between the model and the view.
- **In an interview:** draw the web of links between objects, then replace it with a star around one mediator: "everyone knows the mediator, nobody knows each other". Good fits in LLD problems: chat applications, auction and bidding systems, air traffic control, elevator controllers.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
