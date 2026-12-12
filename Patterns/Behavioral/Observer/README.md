# Observer

## What is Observer?
The Observer design pattern is a behavioral design pattern where one object (the subject) keeps a list of other objects (the observers) and tells all of them automatically when something changes.

Instead of every screen or service asking `Stock` "has the price changed?" again and again, they register once with `stock.attach(...)`, and `Stock` calls `update(...)` on each of them when the price changes.

## When to use it
- One change must reach many other objects, and you do not know in advance how many.
- The objects that react should be easy to add or remove while the program runs.
- You want the subject to stay unaware of what its observers do.

## Real-life example: a stock price feed
Imagine a stock called `ACME`. A phone app (`MobileApp`) wants to show every new price. An email service (`EmailAlert`) wants to send a mail only when the price goes above 110. A `TradingBot` wants to buy or sell on every change.

Without the pattern, `Stock` would call all three by hand inside `setPrice(...)`. Each new listener means editing `Stock`.

With the pattern, `Stock` only knows the `PriceObserver` interface. Each listener registers itself with `attach(...)`. When `setPrice(...)` runs, `Stock` loops over its list and calls `update(symbol, price)` on each one. Each observer decides what to do with the price, and one can leave at any time with `detach(...)`.

Later, the company adds a `DashboardWidget`. You write one new class that implements `PriceObserver` and attach it. `Stock` and the old observers stay the same.

## Structure
![Observer class structure](Diagrams/ClassStructure.png)
- Orange are the two interfaces, blue is the concrete subject and green are the concrete observers. `Stock` holds a list of `PriceObserver` and calls each one when it changes.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Subject (`Subject`)**
   - The interface for anything that can be watched.
   - It has `attach`, `detach` and `notifyObservers`.
2. **Concrete subject (`Stock`)**
   - Holds the state (the price) and the list of observers.
   - When the state changes, it calls `notifyObservers()`.
3. **Observer (`PriceObserver`)**
   - The interface for anything that wants to hear about a change.
   - It has one method: `update(symbol, price)`.
4. **Concrete observers (`MobileApp`, `EmailAlert`, `TradingBot`)**
   - Each one reacts to the change in its own way.
5. **Client (`Main`)**
   - Creates the subject, attaches observers and changes the state.

## Example
- [`Example/Subject.java`](Example/Subject.java): the subject interface.
- [`Example/PriceObserver.java`](Example/PriceObserver.java): the observer interface.
- [`Example/Stock.java`](Example/Stock.java): the concrete subject.
- [`Example/MobileApp.java`](Example/MobileApp.java), [`EmailAlert.java`](Example/EmailAlert.java), [`TradingBot.java`](Example/TradingBot.java): the concrete observers.
- [`Example/Main.java`](Example/Main.java): changes the price three times, and detaches one observer before the last change.

Output:
```
MobileApp: ACME is now 105.0
TradingBot: SELL ACME at 105.0
---
MobileApp: ACME is now 112.0
EmailAlert: ACME crossed 110.0 (now 112.0)
TradingBot: SELL ACME at 112.0
---
TradingBot: BUY ACME at 95.0
```

## Types of Observer
The idea is always "the subject tells its observers when it changes". There are two common ways to pass the data. The code in `Example/` uses type 1.

### 1. Push model
```java
public interface PriceObserver {
    void update(String symbol, double price);   // the subject pushes the data
}

// inside Stock
for (PriceObserver observer : observers) {
    observer.update(symbol, price);
}
```
**Explanation**
- The subject sends the new data inside the call. This is the style in `Example/`.

**Advantages:** simple, and the observer does not need a reference to the subject.

**Disadvantages:** every observer gets the same data, even if it needs less or more.

**Use case:** small, stable data such as a price or a status.

### 2. Pull model
```java
public interface PriceObserver {
    void update(Stock stock);                   // the observer asks for what it needs
}

// inside an observer
public void update(Stock stock) {
    System.out.println(stock.getSymbol() + " is now " + stock.getPrice());
}
```
**Explanation**
- The subject only says "I changed" and passes itself. The observer calls getters to read what it needs.

**Advantages:** each observer reads only what it needs, and the interface does not change when the subject gets new fields.

**Disadvantages:** the observer depends on the subject class, and it may not know what exactly changed.

**Use case:** subjects with a lot of state.

### Comparison summary
| Type | Who sends the data? | Observer needs the subject? | Best use case |
|---|---|---|---|
| 1. Push | The subject | ❌ No | Small data that every observer needs |
| 2. Pull | The observer asks | ✅ Yes | Subjects with a lot of state |

## Benefits
- You add a new observer without changing the subject (Open/Closed Principle).
- The subject and the observers are loosely coupled: the subject only knows the interface.
- Observers can be added and removed at run time.
- One change reaches any number of listeners.

## Limitations
- Do not use it when only one object cares about the change. A direct call is simpler.
- **The order of notification is not guaranteed**, so observers must not depend on running in a certain order.
- **A slow or failing observer** can block or break the loop for the others. Catch exceptions, or notify on another thread.
- **Memory leaks.** If an observer is never detached, the subject keeps it alive. Always `detach(...)` when you are done.
- **Surprise updates.** One change can trigger a chain of updates (an observer changes another subject), which is hard to follow.
- **Not thread-safe by default.** Changing the list while looping over it throws `ConcurrentModificationException`. Use `CopyOnWriteArrayList` if observers can attach from other threads.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | `Stock.setPrice()` calls the phone app, the email service and the bot by hand. A new `DashboardWidget` means editing `Stock`. | Write the widget as a `PriceObserver` and `attach(...)` it. `Stock` does not change. |
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | `Stock` depends on the concrete `MobileApp`, `EmailAlert` and `TradingBot`. | `Stock` depends only on the `PriceObserver` interface. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | `Stock` would hold the price and also know how to display it, email it and trade on it. | `Stock` holds the price and tells observers. Each observer owns its own reaction. |

## Key notes
- **The key line:** "the subject keeps a list of observers and calls each one when it changes".
- **Look-alikes:** Observer is one-to-many and the subject does not know what observers do. Mediator has many objects talking through one coordinator. Pub/Sub adds a broker between the two sides, so they do not know each other at all.
- **Real-world examples:** event listeners in UIs (`ActionListener`), `java.util.concurrent.Flow` and reactive streams, stock tickers, YouTube channel subscriptions, Kafka consumers. The old `java.util.Observable` is deprecated since Java 9.
- **In an interview:** show the subject calling every listener by hand, then replace it with a list of `PriceObserver`: "listeners register themselves, and the subject just loops". Good fits in LLD problems: notifications, order status updates, scoreboards and live feeds.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
