# Adapter

## What is Adapter?
The Adapter design pattern is a structural design pattern that lets two classes with different interfaces work together. A small class sits between them and translates the calls. Neither side changes.

Instead of calling `StripeSdk.createCharge(paise, "INR", token)` all over your code, you call `PaymentProcessor.pay(orderId, rupees)`. `StripeAdapter` does the translation.

## When to use it
- You must use a class you cannot change (a third-party SDK like `StripeSdk` or `PaypalSdk`, or old code).
- Its methods do not match what your code expects (`PaymentProcessor`).
- You want to swap providers without changing the code that uses them.

## Real-life example: paying for an order
Imagine an online shop. When a customer checks out, the shop calls `pay(orderId, amountInRupees)` on a `PaymentProcessor`. That is the one interface the shop's own code knows.

The shop uses two payment companies. Their SDKs (ready-made libraries) are different from each other, and different from our interface:
- `StripeSdk` wants the amount in paise (a whole number), a currency code and a token. It returns a `StripeCharge` with a status text.
- `PaypalSdk` wants the amount as text, like `"1200.00"`. It returns a `PaypalReceipt`.

We cannot change these SDKs, because they are not our code. So we write one small class for each: `StripeAdapter` and `PaypalAdapter`. Each one implements `PaymentProcessor`, holds its SDK, and translates the call. It changes rupees to paise (or to text) and turns the SDK's result into our own `PaymentResult`.

`CheckoutService` only knows `PaymentProcessor`. It does not know which provider is behind it.

Later, the shop adds a third provider. You write one new adapter. `CheckoutService` does not change.

Without the pattern, the translation code (rupees to paise, result types) would spread across the whole app, and every place would depend on the SDKs.

## Structure
![Adapter class structure](Diagrams/ClassStructure.png)
- Blue is the client, orange is the target interface and the adapters, and green are the third-party SDKs. The client talks only to `PaymentProcessor`. Each adapter translates the call for its own SDK.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Target (`PaymentProcessor`)**
   - The interface the client already uses.
   - It has one method: `pay(orderId, amountInRupees)`.
2. **Client (`CheckoutService`)**
   - Works with the target and knows nothing about the SDKs.
3. **Adaptee (`StripeSdk`, `PaypalSdk`)**
   - The existing classes with the incompatible interfaces.
   - We do not change them.
4. **Adapter (`StripeAdapter`, `PaypalAdapter`)**
   - Implements the target and holds an adaptee.
   - Translates each call: names, units and result types.

## Example
- [`Example/PaymentProcessor.java`](Example/PaymentProcessor.java): the target interface.
- [`Example/PaymentResult.java`](Example/PaymentResult.java): our own result type.
- [`Example/StripeSdk.java`](Example/StripeSdk.java), [`StripeCharge.java`](Example/StripeCharge.java): the first third-party SDK (it works in paise and returns its own status text).
- [`Example/PaypalSdk.java`](Example/PaypalSdk.java), [`PaypalReceipt.java`](Example/PaypalReceipt.java): the second SDK (it takes the amount as text).
- [`Example/StripeAdapter.java`](Example/StripeAdapter.java), [`PaypalAdapter.java`](Example/PaypalAdapter.java): the adapters.
- [`Example/CheckoutService.java`](Example/CheckoutService.java): the client.
- [`Example/Main.java`](Example/Main.java): pays one order through each provider.

Output:
```
[Stripe] charging 49950 INR
PAID (ch_order-101)
[PayPal] paying 1200.00 INR
PAID (PP-order-102)
```
The same `checkout(...)` call works for both providers. Stripe got paise (`49950`), and PayPal got text (`1200.00`).

## Types of Adapter
An adapter can be written in a few ways. The code in `Example/` uses type 1.

### 1. Object adapter (uses composition)
```java
public class StripeAdapter implements PaymentProcessor {
    private final StripeSdk stripe;                  // has-a

    public StripeAdapter(StripeSdk stripe) {
        this.stripe = stripe;
    }

    @Override
    public PaymentResult pay(String orderId, double amountInRupees) {
        StripeCharge charge = stripe.createCharge(Math.round(amountInRupees * 100), "INR", orderId);
        return new PaymentResult("succeeded".equals(charge.getStatus()), charge.getId());
    }
}
```
**Explanation**
- The adapter **holds** the adaptee in a field and forwards calls to it. This is the one in `Example/StripeAdapter.java`.

**Advantages:** works with the adaptee **and any of its subclasses**. You can swap the adaptee at run time. Works even if the adaptee class is `final`.

**Disadvantages:** you cannot override the adaptee's own methods easily.

**Use case:** the default choice.

### 2. Class adapter (uses inheritance)
```java
public class StripeClassAdapter extends StripeSdk implements PaymentProcessor {

    @Override
    public PaymentResult pay(String orderId, double amountInRupees) {
        StripeCharge charge = createCharge(Math.round(amountInRupees * 100), "INR", orderId);   // inherited call
        return new PaymentResult("succeeded".equals(charge.getStatus()), charge.getId());
    }
}
```
**Explanation**
- The adapter **extends** the adaptee and **implements** the target. It is its own adaptee.
- Java has no multiple inheritance of classes, so this works only when the target is an interface.

**Advantages:** one object instead of two. You can override the adaptee's behavior.

**Disadvantages:** it is tied to one concrete adaptee class, and it cannot adapt a `final` class. Inheritance is a stronger link than composition, so prefer type 1.

**Use case:** the target is an interface and you must change the adaptee's behavior.

### 3. Two-way adapter
```java
public interface CelsiusSensor    { double getCelsius(); }
public interface FahrenheitSensor { double getFahrenheit(); }

public class TwoWayTemperatureAdapter implements CelsiusSensor, FahrenheitSensor {
    private double celsius;

    public TwoWayTemperatureAdapter(double celsius) { this.celsius = celsius; }

    @Override public double getCelsius()    { return celsius; }
    @Override public double getFahrenheit() { return celsius * 9 / 5 + 32; }
}
```
**Explanation**
- An adapter that implements **both** interfaces, so it can be used by code written for either side.

**Advantages:** old and new code can share one object.

**Disadvantages:** more complex. Needed only when both sides really must use the same object.

**Use case:** both sides need to use the same object.

### 4. Lambda adapter (when the target is a functional interface)
```java
PaymentProcessor stripeProcessor = (orderId, rupees) -> {
    StripeCharge charge = stripe.createCharge(Math.round(rupees * 100), "INR", orderId);
    return new PaymentResult("succeeded".equals(charge.getStatus()), charge.getId());
};
```
**Explanation**
- If the target has one method, a lambda is a small adapter and no class is needed. `PaymentProcessor` has one method, so this works.

**Advantages:** the shortest code, good for a quick one-off.

**Disadvantages:** hard to reuse and to test on its own. For real adapters, a named class is clearer.

**Use case:** the target has one method, and it is a quick one-off.

### Comparison summary

| Type | Uses | Can adapt a `final` class? | Best use case |
|---|---|---|---|
| 1. Object adapter | Composition | ✅ Yes | The default choice |
| 2. Class adapter | Inheritance | ❌ No | The target is an interface and you must change the adaptee's behavior |
| 3. Two-way adapter | Composition | ✅ Yes | Both sides need to use the same object |
| 4. Lambda adapter | A lambda | ✅ Yes | The target has one method, and it is a quick one-off |

## Benefits
- Reuses a class you cannot change, such as a third-party SDK or old code.
- Keeps the translation code in one place, and the rest of your code clean.
- Follows the Open/Closed Principle: to add a new provider, add a new adapter and change nothing else.
- You can wrap a third-party library so that the rest of your code does not depend on it.
- It helps when you move from an old system to a new one, one piece at a time.

## Limitations
- Do not use it when you own both sides and can simply change one interface. Change it directly.
- Do not use it when you need to add new behavior, not only translate. Use Decorator (adds behavior) or Facade (simplifies a big subsystem).
- Do not use it when the two interfaces are already the same. An adapter would do nothing.
- Every adapter is one more class to write and test.
- Keep adapters thin. Only translate. Business rules inside an adapter will be hard to find.
- Do not leak the adaptee's types through the target interface. In the example, `PaymentResult` is our own type, not `StripeCharge`.
- Watch for lost information. If the SDK returns more details than the target can hold, decide what to keep.
- Converting units and formats (rupees to paise, number to text) is a common source of bugs. Test it.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | `CheckoutService` would call `StripeSdk` and `PaypalSdk` directly, so the high-level checkout code depends on two concrete third-party classes. | `CheckoutService` depends only on the `PaymentProcessor` interface. The SDK details stay behind `StripeAdapter` and `PaypalAdapter`. |
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | A third provider means editing `CheckoutService` again, for example with another `if (provider == ...)` branch. | You write one new adapter. `CheckoutService` is not edited. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | Checkout code would also do the rupees-to-paise and rupees-to-text conversion and map each SDK's result, so it changes for two reasons. | Each adapter has one job: translate. `CheckoutService` only handles the checkout. |

## Key notes
- **Real-world examples:** `java.util.Arrays.asList(...)` adapts an array to the `List` interface. `InputStreamReader` adapts a byte stream (`InputStream`) to a character reader (`Reader`). Payment, SMS and email gateways wrap many vendors behind one interface. Spring's `HandlerAdapter` lets the framework call many kinds of controllers in one way.
- **Look-alike patterns:** Adapter changes an interface so things fit. Decorator keeps the interface and adds behavior. Facade makes a new, simpler interface for a whole subsystem. Proxy keeps the same interface and controls access.
- **In an interview:** give the one-line picture: "the adapter changes the shape of one interface so it fits the other, and neither side changes." Say that there are two styles: object adapter (holds the adaptee, as in the example) and class adapter (inherits from it). In Java, the object adapter is the usual choice because it uses composition.
- **In the Payment Gateway problem:** the target interface is the core of your design, and each provider gets one adapter.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
