# Strategy

## What is Strategy?
The Strategy design pattern is a behavioral design pattern that puts each way of doing a job into its own class, and lets you pick one of them while the program runs.

Instead of one big `if / else` that checks the shipping type inside `Order`, you give `Order` a `ShippingStrategy` and call `cost()` on it.

## When to use it
- One job can be done in several ways (shipping cost, payment, sorting, pricing) and you pick one at run time.
- You have a long `if / else` or `switch` on a "type" that keeps growing.
- You want to add a new way without editing the code that already works.

## Real-life example: shipping cost in a shop
An online shop charges for shipping. At first there is only standard shipping, so `Order` has one formula.

Then express shipping arrives, then a "free shipping" promotion. Without the pattern, `Order.shippingCost()` becomes a `switch` with a branch for each type, and every new rule means editing `Order` again.

With the pattern, each rule is a small class (`StandardShipping`, `ExpressShipping`, `FreeShipping`) that implements `ShippingStrategy`. `Order` holds one of them and calls `cost(weightKg)`. It does not know or care which one it is. The customer can even change the choice at checkout with `setShipping(...)`.

Later, the shop adds "pickup from store". You write one new class, `PickupShipping`. `Order` and the old strategies stay the same.

## Structure
![Strategy class structure](Diagrams/ClassStructure.png)
- Orange is the strategy interface, green are the concrete strategies and blue is the context. `Order` holds a `ShippingStrategy`, and each concrete strategy implements it.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Strategy (`ShippingStrategy`)**
   - The interface that every way of doing the job follows.
   - It has one method: `cost(weightKg)`.
2. **Concrete strategies (`StandardShipping`, `ExpressShipping`, `FreeShipping`)**
   - Each one is one way of doing the job.
3. **Context (`Order`)**
   - Holds a strategy and calls it.
   - It has `setShipping(...)`, so the strategy can be swapped at run time.
4. **Client (`Main`)**
   - Picks the strategy and gives it to the context.

## Example
- [`Example/ShippingStrategy.java`](Example/ShippingStrategy.java): the strategy interface.
- [`Example/StandardShipping.java`](Example/StandardShipping.java), [`ExpressShipping.java`](Example/ExpressShipping.java), [`FreeShipping.java`](Example/FreeShipping.java): the concrete strategies.
- [`Example/Order.java`](Example/Order.java): the context.
- [`Example/Main.java`](Example/Main.java): prices the same 2 kg order with three strategies by swapping them.

Output:
```
Standard: 7.0
Express: 20.0
Free: 0.0
```

## Types of Strategy
The idea is always "hide each way of doing the job behind one interface". There are two common styles in Java. The code in `Example/` uses type 1.

### 1. Class-based Strategy (the GoF version)
```java
public interface ShippingStrategy {
    double cost(double weightKg);
}

public class ExpressShipping implements ShippingStrategy {
    @Override
    public double cost(double weightKg) {
        return 15.0 + 2.5 * weightKg;
    }
}
// Order order = new Order(2.0, new ExpressShipping());
```
**Explanation**
- Each strategy is a named class that implements the interface. This is the style in `Example/`.

**Advantages:** a strategy can have its own fields (for example a rate loaded from config) and is easy to test alone.

**Disadvantages:** one small class per way.

**Use case:** strategies that hold data or have several methods.

### 2. Functional (lambda) Strategy
```java
import java.util.function.DoubleUnaryOperator;

public class Order {
    private final double weightKg;
    private DoubleUnaryOperator shipping;

    public Order(double weightKg, DoubleUnaryOperator shipping) {
        this.weightKg = weightKg;
        this.shipping = shipping;
    }

    public double shippingCost() {
        return shipping.applyAsDouble(weightKg);
    }
}
// Order order = new Order(2.0, kg -> 5.0 + kg);
```
**Explanation**
- If the strategy has one method, a lambda or a method reference can replace the class.

**Advantages:** very short, no extra classes.

**Disadvantages:** a lambda has no name and no state, so it is harder to reuse, log and test.

**Use case:** small, one-line rules, like a comparator for sorting.

### Comparison summary
| Type | Works with | Can keep its own state easily? | Best use case |
|---|---|---|---|
| 1. Class-based | Any interface | ✅ Yes | Strategies with data or several methods |
| 2. Functional | One-method interfaces | ❌ Not easily | Small, quick rules |

## Benefits
- You add a new way without changing `Order` (Open/Closed Principle).
- Each way lives in its own small class (Single Responsibility Principle).
- It removes long `if / else` chains.
- You can swap the way at run time.
- It prefers composition (holding an object) over inheritance (extending a class).

## Limitations
- Do not use it when there are only two fixed ways that never change. A simple `if` is clearer.
- **More classes.** Each way is a class, which is extra code for small rules.
- **The client must know the strategies** to choose one. If the choice itself is complicated, put it in a factory.
- **Strategies share one interface**, so a strategy that needs different data than the others makes the interface awkward.
- Do not confuse it with State: Strategy is chosen from outside and usually stays the same, while State changes by itself as the object moves between states.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | Every new shipping rule (like pickup) means editing the `switch` inside `Order.shippingCost()`, code that already works. | Write a new `PickupShipping` class. `Order` and the old strategies stay untouched. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | `Order` holds the order data and also every shipping formula, so a change to express pricing means opening `Order`. | Each formula lives in its own class (`StandardShipping`, `ExpressShipping`, `FreeShipping`). `Order` only holds the weight and calls one. |
| [Composition over Inheritance](../../../Principles/CompositionOverInheritance/) | The other way to vary the cost is subclasses like `ExpressOrder` and `FreeShippingOrder`. They are fixed when you write the code, and they multiply. | `Order` has a `ShippingStrategy` and can swap it at run time with `setShipping(...)`. |
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | `Order` depends on the concrete formulas written inside it. | `Order` depends only on the `ShippingStrategy` interface. |

## Key notes
- **The key line:** "the context has a strategy, and calls it instead of deciding itself".
- **Look-alikes:** Strategy and State have the same shape. Strategy is picked by the client and the strategies do not know each other. In State, the states switch each other. Decorator wraps to add behavior, while Strategy replaces the behavior.
- **Real-world examples:** `Comparator` passed to `Collections.sort(...)`, `ThreadPoolExecutor` rejection policies, Spring's pluggable password encoders.
- **In an interview:** show the `switch` that grows with every new type, then replace it with the interface: "each rule is a class, and the context just calls it". Good fits in LLD problems: pricing and discounts, payment methods, parking fees, matching and ranking rules.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
