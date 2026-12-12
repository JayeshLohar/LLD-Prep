# Chain Of Responsibility

## What is Chain Of Responsibility?
The Chain Of Responsibility design pattern is a behavioral design pattern that passes a request along a chain of handlers. Each handler decides to deal with the request or to pass it to the next handler.

Instead of the client (or one big method) checking "who can approve this?" with a long `if / else`, you link small handlers (`TeamLead`, `Manager`, `Director`) into a chain and send the request to the first one.

## When to use it
- More than one object can handle a request, and you do not know in advance which one will.
- You want to send a request without naming the receiver.
- The set of handlers, or their order, should be easy to change at run time.

## Real-life example: expense approval
A company has rules for approving expenses. A team lead can approve up to 1,000, a manager up to 5,000 and a director up to 20,000. Anything above that is not approved by anyone.

Without the pattern, one method holds the whole rule: `if (amount <= 1000) ... else if (amount <= 5000) ... else if ...`. Every new level or limit means editing this method, and the code that sends the request must know all the rules.

With the pattern, each person is a handler (`Approver`) with its own limit. In `Main`, they are linked: `TeamLead -> Manager -> Director`. The client calls `chain.approve(amount)` on the first handler only. If `TeamLead` cannot approve, it passes the request to `Manager`, and so on. Whoever can handle the request does so, and the chain stops there.

Later, the company adds a `Vp` for amounts up to 100,000. You write one class and add it to the chain after `Director`. The other handlers and the client stay the same.

## Structure
![Chain Of Responsibility class structure](Diagrams/ClassStructure.png)
- Orange is the handler base class and green are the concrete handlers. Every `Approver` holds a reference to the next `Approver`, which is what makes the chain.

This is how one request travels through the chain in the example:

![Request flow](Diagrams/RequestFlow.png)
- Each handler either approves (down) or passes the request on (right). If nobody can handle it, the request falls off the end of the chain.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Handler (`Approver`)**
   - The abstract class every handler extends.
   - It keeps the `next` handler, and `approve(amount)` decides: handle it, or pass it on.
2. **Concrete handlers (`TeamLead`, `Manager`, `Director`)**
   - Each one has its own rule in `canApprove(amount)`.
3. **Client (`Main`)**
   - Builds the chain with `setNext(...)` and sends every request to the first handler.

## Example
- [`Example/Approver.java`](Example/Approver.java): the handler base class, with the "handle or pass on" logic.
- [`Example/TeamLead.java`](Example/TeamLead.java), [`Manager.java`](Example/Manager.java), [`Director.java`](Example/Director.java): the concrete handlers.
- [`Example/Main.java`](Example/Main.java): builds the chain and sends four amounts through it.

Output:
```
TeamLead approved 500.0
Manager approved 3000.0
Director approved 15000.0
Nobody can approve 50000.0
```

## Types of Chain Of Responsibility
The idea is always "a request moves along a chain until someone handles it". There are two common variations. The code in `Example/` uses type 1.

### 1. Stop at the first handler that can handle it
```java
public void approve(double amount) {
    if (canApprove(amount)) {
        System.out.println(name() + " approved " + amount);
    } else if (next != null) {
        next.approve(amount);                 // pass it on
    } else {
        System.out.println("Nobody can approve " + amount);
    }
}
```
**Explanation**
- Exactly one handler deals with the request, and then the chain stops. This is the style in `Example/`.

**Advantages:** simple, and each request is handled once.

**Disadvantages:** if no handler matches, the request can be lost, so you need a default (like "Nobody can approve").

**Use case:** approvals, support levels, exception handlers.

### 2. Every handler works on the request (a pipeline)
```java
public void handle(Request request) {
    process(request);                          // do its own part
    if (next != null) {
        next.handle(request);                  // always pass it on
    }
}
```
**Explanation**
- Each handler does its part and always passes the request on. A handler may also stop the chain early, for example when a check fails.

**Advantages:** you build a flow out of small, reusable steps.

**Disadvantages:** the order matters, and a bug in one step can affect all the later ones.

**Use case:** middleware, servlet filters, validation steps, logging pipelines.

### Comparison summary
| Type | Who handles the request? | Does the chain always run to the end? | Best use case |
|---|---|---|---|
| 1. Stop at the first | One handler | ❌ No, it stops when handled | Approvals, escalation |
| 2. Pipeline | Every handler | ✅ Yes, unless one stops it | Middleware, validation |

## Benefits
- The sender is separate from the receivers: the client only knows the first handler (loose coupling).
- Each handler has one rule (Single Responsibility Principle).
- You can add, remove or reorder handlers without changing the others (Open/Closed Principle).
- The chain can be built or changed at run time.

## Limitations
- Do not use it when there is only one handler, or when the receiver is always known. A direct call is simpler.
- **A request can go unhandled.** If no handler matches, nothing happens unless you add a default at the end.
- **Hard to debug.** The path of a request is only visible at run time, and you must follow the links to see who handled it.
- **Long chains are slow.** A request may pass through many handlers before one deals with it.
- **The order matters.** The same handlers in a different order can give a different result, so keep the setup in one place.
- **Cycles.** If a handler is linked back to an earlier one, the request loops forever.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | A new approval level (a `Vp`) means editing the one big `if / else` that holds all the limits. | Write one `Vp` class and add it to the chain after `Director`. The other handlers stay the same. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | One method knows every limit and every approver, so it changes for every rule. | Each handler (`TeamLead`, `Manager`, `Director`) knows only its own limit. |

## Key notes
- **The key line:** "each handler either handles the request or passes it to the next one".
- **Look-alikes:** Decorator also wraps and delegates, but it always calls the wrapped object and adds behavior, while a handler may stop the chain. Command turns a request into an object, while Chain Of Responsibility decides who handles it. Composite is often used to build the chain structure.
- **Real-world examples:** servlet `Filter` chains and Spring Security filters, middleware in web frameworks, Java's `try / catch` blocks passing exceptions up, logging levels, customer support levels (L1, L2, L3).
- **In an interview:** show one big `if / else` for approval, then split each rule into its own handler: "each handler knows one rule and the next one". Good fits in LLD problems: ATM cash dispensing (the 500, 100, 50 note handlers), logger levels, approval flows, request validation.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
