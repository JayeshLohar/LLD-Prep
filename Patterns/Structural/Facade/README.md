# Facade

## What is Facade?
The Facade design pattern is a structural design pattern that gives the client one simple class in front of a group of complex classes. The client calls one method, and the facade calls the other classes in the right order.

Instead of calling `InventoryService`, `PaymentService`, `ShippingService` and `NotificationService` one by one, the client calls `orderFacade.placeOrder(orderId, amount)`.

## When to use it
- A task needs several classes working together (four services for one order).
- You do not want every client to know all those classes and their order.
- You want one simple entry point, like `OrderFacade.placeOrder()`.

## Real-life example: placing an order
Imagine a shopping app. To place one order, the app must do four things, in this order:
1. Reserve the items (`InventoryService`).
2. Take the payment (`PaymentService`).
3. Book the delivery (`ShippingService`).
4. Tell the customer (`NotificationService`).

If the payment is declined, the app must also give the reserved items back.

You do not want every screen and every client to repeat these steps. So `OrderFacade` has one method, `placeOrder()`. The client calls it and gets a tracking id, or `null` if the order failed. The facade knows the four services, the order of the steps and the undo step.

Later, the company adds a loyalty-points service. You add one call inside `OrderFacade`. The clients do not change at all.

Without the pattern, the same long code is copied in many places, and each client must know all four services. When one service changes, you must fix every client.

## Structure
![Facade class structure](Diagrams/ClassStructure.png)
- Blue is the client, orange is the facade and green are the subsystem classes. The client makes one call to `OrderFacade`, and the facade calls the four services in the right order.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Facade (`OrderFacade`)**
   - Knows which subsystem classes to call, and in what order.
   - It offers a few simple methods, here `placeOrder()`.
2. **Subsystem classes (`InventoryService`, `PaymentService`, `ShippingService`, `NotificationService`)**
   - Do the real work.
   - They do not know the facade exists.
3. **Client (`Main`)**
   - Calls the facade instead of the subsystem classes.

## Example
- [`Example/InventoryService.java`](Example/InventoryService.java), [`PaymentService.java`](Example/PaymentService.java), [`ShippingService.java`](Example/ShippingService.java), [`NotificationService.java`](Example/NotificationService.java): the four subsystem classes.
- [`Example/OrderFacade.java`](Example/OrderFacade.java): the facade. It runs the steps in order, and releases the stock if the payment fails.
- [`Example/Main.java`](Example/Main.java): places one order that works and one that is declined.

Output:
```
[Inventory] reserved items for order-1
[Payment] charged 499.0 for order-1
[Shipping] booked delivery TRK-order-1
[Notification] sent confirmation for order-1 (TRK-order-1)
Result: TRK-order-1

[Inventory] reserved items for order-2
[Payment] declined 50000.0 for order-2
[Inventory] released items for order-2
Result: null
```

## Benefits
- The client code is simple. It makes one call instead of four.
- The client depends on one class, not on the whole subsystem (low coupling).
- When a subsystem class changes, you fix the facade, not every client.
- It lets you split a system into layers, with one entry point for each layer.

## Limitations
- Do not use it when the subsystem is already simple. The facade would be an empty wrapper.
- Do not use it when clients need all the details and the full control of the subsystem. A facade could get in their way.
- **God object.** If the facade keeps getting new methods and logic, it turns into a huge class that knows everything. Keep it thin, or split it into several facades. It should only coordinate, so keep business rules out of it.
- **Hiding is not blocking.** The subsystem classes are still public, so a client can still skip the facade. That is fine, and often useful, but it means the facade is a convenience and not a wall.
- **Hidden failures.** The example returns `null` when something fails. In real code, return a clear result or throw a clear exception, and undo the earlier steps (the example releases the stock).

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | Every client that places an order would also own the workflow: reserve stock, take payment, book shipping, notify, and give the stock back if payment fails. | `OrderFacade` owns the workflow. Clients only ask to place an order. |
| [DRY](../../../Principles/DryKissYagni/DRY/) | The same four-step code with its undo step is copied into every screen or client, and a fix must be made in each copy. | The steps are written once in `OrderFacade.placeOrder()`. |
| [KISS](../../../Principles/DryKissYagni/KISS/) | Each client must learn four services and the right order to call them. | Each client makes one call and gets a tracking id (or `null`). |

A facade is a concrete class, so it does not by itself give you Dependency Inversion. Add an interface in front of it if clients should depend on an abstraction.

## Key notes
- **Facade vs Adapter:** a facade makes a new, simpler interface for many classes. An adapter makes one existing interface match another.
- **Other look-alikes:** Mediator (the objects talk to the mediator and to each other through it, so it is two-way) and Proxy (same interface as the real object, controls access).
- **Law of Demeter:** the client talks to one friend (the facade), not to many strangers (the four services).
- **Real-world examples:** framework entry points that hide many classes (like `javax.faces.context.FacesContext`), service classes in layered applications (an `OrderService` that calls many repositories and clients), a `JdbcTemplate`-style helper that hides connection, statement and cleanup code, and a "checkout" or "booking" API that hides several internal services.
- **In an interview:** start with the picture, "one door instead of four". In LLD problems, the facade is often your service class: `OrderService.placeOrder(...)` or `BookingService.book(...)`.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
