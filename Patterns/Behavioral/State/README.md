# State

## What is State?
The State design pattern is a behavioral design pattern that lets an object change its behavior when its internal state changes. The object looks as if it changed its class.

Instead of one big `if / else` on a status field inside every method of `Order`, you give each stage its own class (`NewState`, `PaidState`, `ShippedState`, `CancelledState`). `Order` hands every call to its current state object.

## When to use it
- An object behaves differently depending on its current stage, and it has many stages.
- You have the same `if (status == ...)` or `switch` repeated in many methods.
- The rules for moving from one stage to another are part of the design (for example "a shipped order cannot be cancelled").

## Real-life example: an order in an online shop
An order has a life: it is created, paid, shipped, or cancelled. The same actions (`pay()`, `ship()`, `cancel()`) must do different things at each stage. You cannot ship an unpaid order, you cannot cancel a shipped order, and a cancelled order refuses everything.

Without the pattern, each of the three methods in `Order` is a `switch` on a status field. Every new stage (say "returned") means editing all of them, and one forgotten branch is a bug.

With the pattern, each stage is a class that implements `OrderState`. `NewState.pay()` prints "Payment received" and moves the order to `PaidState`. `NewState.ship()` says "Cannot ship: not paid yet". `Order` has no `if` at all: `pay()` just calls `state.pay(this)`.

Later, the shop adds a "returned" stage. You write `ReturnedState` and change only the state that leads to it (`ShippedState`). The other classes stay the same.

## Structure
![State class structure](Diagrams/ClassStructure.png)
- Blue is the context, orange is the state interface and green are the concrete states. `Order` holds one `OrderState` and every concrete state implements it.

The states also call `order.setState(...)` to move the order on. The diagram below shows which moves are allowed in the example:

![State transitions](Diagrams/StateTransitions.png)
- Each arrow is an action that changes the state. `ShippedState` and `CancelledState` are final: no action moves them anywhere.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **State (`OrderState`)**
   - The interface for what an order can do: `pay`, `ship`, `cancel`.
2. **Concrete states (`NewState`, `PaidState`, `ShippedState`, `CancelledState`)**
   - Each one is one stage. It decides what each action does, and which state comes next.
3. **Context (`Order`)**
   - Holds the current state and passes every action to it.
   - It has `setState(...)`, which the states use to change the stage.
4. **Client (`Main`)**
   - Creates the order and calls its actions. It never touches the states.

## Example
- [`Example/OrderState.java`](Example/OrderState.java): the state interface.
- [`Example/Order.java`](Example/Order.java): the context.
- [`Example/NewState.java`](Example/NewState.java), [`PaidState.java`](Example/PaidState.java), [`ShippedState.java`](Example/ShippedState.java), [`CancelledState.java`](Example/CancelledState.java): the concrete states.
- [`Example/Main.java`](Example/Main.java): walks one order through pay, ship and a late cancel, then cancels another order and tries to ship it.

Output:
```
Cannot ship: not paid yet
Payment received
Already paid
Order shipped
Cannot cancel: already shipped
---
Payment received
Order cancelled, money refunded
Cannot ship: order is cancelled
```

## Types of State
The idea is always "one class per stage, and the context calls the current one". There are two common ways to decide who changes the state. The code in `Example/` uses type 1.

### 1. State changes itself (the GoF version)
```java
public class NewState implements OrderState {
    @Override
    public void pay(Order order) {
        System.out.println("Payment received");
        order.setState(new PaidState());      // the state picks the next state
    }
    // ship() and cancel() omitted
}
```
**Explanation**
- Each state knows what comes next and calls `order.setState(...)`. This is the style in `Example/`.

**Advantages:** the context stays tiny, and adding a state touches only a few classes.

**Disadvantages:** the states know about each other, and the full flow is spread over many classes.

**Use case:** workflows with a few clear transitions, like an order or a vending machine.

### 2. Context (or a table) changes the state
```java
public class Order {
    private OrderState state = NewState.INSTANCE;

    public void pay() {
        state.pay();
        state = nextState(state, Event.PAY);   // one place holds the whole flow
    }
}
```
**Explanation**
- The states only do the action. The context, or a transition table, decides the next state.

**Advantages:** the whole flow is in one place, which is easy to read and to check.

**Disadvantages:** the context grows, and it needs to know every state.

**Use case:** many states with many transitions, where you want one table to review.

### Comparison summary
| Type | Who picks the next state? | Where is the flow? | Best use case |
|---|---|---|---|
| 1. State changes itself | The state | Spread over the states | Few, clear transitions |
| 2. Context or table | The context | One place | Many states and transitions |

## Benefits
- It removes long `if / else` and `switch` chains on a status field.
- Each stage lives in its own class (Single Responsibility Principle).
- You add a new stage without editing the old ones (Open/Closed Principle).
- Illegal actions are handled in the state where they are illegal, so they cannot be forgotten.

## Limitations
- Do not use it when there are only two or three states with simple rules. An `enum` and a `switch` are shorter.
- **More classes.** Every stage is a class, and each one must handle every action.
- **States know each other** when they pick the next state, so they are coupled.
- **Object churn.** The example creates a new state object on every move. Stateless states can be shared as single instances.
- Do not confuse it with Strategy: Strategy is picked from outside and usually stays the same, while State changes by itself as the object moves on.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | A new stage (like "returned") means editing all three methods, `pay()`, `ship()` and `cancel()`, because each one is a `switch` on the status. | Write `ReturnedState` and change only the state that leads to it (`ShippedState`). |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | `Order` holds the rules of every stage at once, so one class changes for many reasons. | Each stage has its own class (`NewState`, `PaidState`, `ShippedState`, `CancelledState`) with only that stage's rules. |
| [DRY](../../../Principles/DryKissYagni/DRY/) | The same `switch (status)` is repeated in every action, and one forgotten branch is a bug. | The rule for "what is allowed in this stage" lives in one place, the state class. |

## Key notes
- **The key line:** "the object holds its current state, and the state decides what each action does".
- **Look-alikes:** State and Strategy have the same shape. In Strategy the client picks the algorithm and the strategies do not know each other. In State the states switch each other and the client does not choose.
- **Real-world examples:** order and payment status, vending machine, ATM, traffic light, media player (playing, paused, stopped), TCP connection states, document workflow (draft, review, published).
- **In an interview:** show a `switch` on a status repeated in every method, then replace it with one class per stage: "each state says what each action does here". Draw the transition diagram first. Good fits in LLD problems: vending machine, ATM, elevator, order and booking lifecycles.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
