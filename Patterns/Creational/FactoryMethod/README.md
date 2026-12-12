# Factory Method

## What is Factory Method?
The Factory Method design pattern is a creational design pattern where you don't create an object directly with `new`. You ask a factory (a creator) to create it for you.

This lets you change the type of object being created without changing your main logic.

Instead of calling `new EmailNotification()` directly, you call a factory method like `createNotification()`. That method decides which class to create, and the rest of the code only uses the `Notification` interface.

## When to use it
- You need to create objects based on input or conditions (email, SMS or push).
- You want to keep the object creation logic in one place.
- You often add new types of objects (for example, a new `WhatsAppNotification`).

## Real-life example: a notification app
Imagine an app that tells a user "Your order has shipped". Some users want an email, some want an SMS, and some want a push message.

The code that sends the message should not care which one it is. It only knows `Notification`, which has one method, `send()`. It asks a service (`EmailService`, `SmsService` or `PushService`) to make the right notification, and then calls `send()`.

Later, the company adds WhatsApp. You write a new `WhatsAppNotification` and a new `WhatsAppService`. The code that sends the message does not change at all.

Without the pattern, that sending code would have a conditional check for every channel, and you would edit it again for each new one. This breaks the Open/Closed Principle (code should be open for new features, but closed for editing).

## Structure
![Factory Method class structure](Diagrams/ClassStructure.png)
- Blue boxes are creators, green boxes are products. Each concrete creator overrides `createNotification()` and returns its own product.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Product (`Notification`)**
   - The common interface for everything the factory makes.
   - It says what every notification can do: `send(message)`.
2. **Concrete products (`EmailNotification`, `SmsNotification`, `PushNotification`)**
   - The real classes. Each one sends in its own way.
3. **Creator (`NotificationService`)**
   - Declares the factory method `createNotification()`.
   - Also holds the shared logic (`notifyUser`), which uses the product without knowing its class.
4. **Concrete creators (`EmailService`, `SmsService`, `PushService`)**
   - Each one overrides the factory method and returns its own product.
   - This is where `new` is written, and it is the only place.
5. **Client (`Main`)**
   - Picks a service once, then works only with `NotificationService`.

## Example
- [`Example/Notification.java`](Example/Notification.java): the product interface.
- [`Example/EmailNotification.java`](Example/EmailNotification.java), [`SmsNotification.java`](Example/SmsNotification.java), [`PushNotification.java`](Example/PushNotification.java): the concrete products.
- [`Example/NotificationService.java`](Example/NotificationService.java): the abstract creator with the factory method.
- [`Example/EmailService.java`](Example/EmailService.java), [`SmsService.java`](Example/SmsService.java), [`PushService.java`](Example/PushService.java): the concrete creators.
- [`Example/Main.java`](Example/Main.java): runs the example.

Output:
```
Email: [22 chars] Your order has shipped
SMS: [22 chars] Your order has shipped
Push: [22 chars] Your order has shipped
```

## Types of factories
People use the word "factory" for several different things. Only type 4 is the real GoF Factory Method, but you should know all of them. The code in `Example/` uses type 4.

### 1. Simple Factory (not a GoF pattern)
```java
public class NotificationFactory {
    public static Notification create(String type) {
        switch (type) {
            case "EMAIL": return new EmailNotification();
            case "SMS":   return new SmsNotification();
            case "PUSH":  return new PushNotification();
            default: throw new IllegalArgumentException("Unknown type: " + type);
        }
    }
}
```
**Explanation**
- One class with one method. The method checks a value and returns the right object.

**Advantages:** very easy, and the caller no longer uses `new`.

**Disadvantages:** for a new type you must edit the `switch`. That breaks the Open/Closed Principle.

**Use case:** a small list of types that will not change.

### 2. Static factory method
```java
public class Money {
    private final long paise;

    private Money(long paise) {
        this.paise = paise;
    }

    public static Money ofRupees(long rupees) { return new Money(rupees * 100); }
    public static Money ofPaise(long paise)   { return new Money(paise); }
    public static Money zero()                { return new Money(0); }
}
```
**Explanation**
- A `static` method on the class itself that returns an instance. It is used instead of (or next to) a public constructor.
- It comes from *Effective Java*, not from the GoF book. Examples in the JDK: `List.of(...)`, `Integer.valueOf(...)`, `LocalDate.of(...)`.

**Advantages:** the name says what you get (`ofRupees` is clearer than a constructor). It can return a cached object or a subtype.

**Disadvantages:** a subclass cannot change what is created.

**Use case:** you want clear names instead of constructors.

### 3. Parameterized factory method
```java
public class DefaultNotificationCreator {
    public Notification create(String type) {
        switch (type) {
            case "EMAIL": return new EmailNotification();
            case "SMS":   return new SmsNotification();
            default: throw new IllegalArgumentException("Unknown type: " + type);
        }
    }
}

public class FestivalNotificationCreator extends DefaultNotificationCreator {
    @Override
    public Notification create(String type) {
        if ("PUSH".equals(type)) {
            return new PushNotification();     // a new kind, added without touching the parent
        }
        return super.create(type);             // everything else: ask the parent
    }
}
```
**Explanation**
- A factory method that takes a value to choose the product. A subclass can override it to add new kinds, and pass the rest to its parent.

**Advantages:** one method for many products, and subclasses can extend the list.

**Disadvantages:** the `String` is not checked by the compiler. Use an `enum` for the type if you can.

**Use case:** one creator method for many products, where subclasses add more.

### 4. Classic Factory Method (the GoF pattern)
```java
public abstract class NotificationService {
    protected abstract Notification createNotification();    // the factory method

    public void notifyUser(String message) {
        Notification notification = createNotification();    // the subclass decides the type
        notification.send(message);
    }
}

public class SmsService extends NotificationService {
    @Override
    protected Notification createNotification() {
        return new SmsNotification();
    }
}
```
**Explanation**
- The creator is an abstract class. It has a method that does the work (`notifyUser`) and an abstract factory method (`createNotification`).
- Each subclass decides which product to create. No conditional is needed.

**Advantages:** a new type is a new subclass. Existing code does not change.

**Disadvantages:** one extra creator class for each product.

**Use case:** a fixed algorithm (`notifyUser`) where subclasses choose the product.

### 5. Registry-based factory (a modern, common version)
```java
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class NotificationRegistry {
    private final Map<String, Supplier<Notification>> makers = new HashMap<>();

    public void register(String type, Supplier<Notification> maker) {
        makers.put(type, maker);
    }

    public Notification create(String type) {
        Supplier<Notification> maker = makers.get(type);
        if (maker == null) {
            throw new IllegalArgumentException("Unknown type: " + type);
        }
        return maker.get();
    }
}
// registry.register("EMAIL", EmailNotification::new);
```
**Explanation**
- Keep a map from a name to a "maker" (a `Supplier`). New types are added by registering them, so no class has to be edited.

**Advantages:** follows Open/Closed, needs no inheritance, and is easy to load from config or plugins.

**Disadvantages:** mistakes show up at run time (an unregistered name), not at compile time.

**Use case:** types are added often, or come from config or plugins.

### Comparison summary

| Type | Open/Closed? | Uses inheritance? | Best use case |
|---|---|---|---|
| 1. Simple Factory | ❌ No | ❌ No | A small, stable list of types |
| 2. Static factory method | n/a | ❌ No | Clear names instead of constructors |
| 3. Parameterized | ⚠️ Partly | ✅ Yes | One method for many products, subclasses extend it |
| 4. Classic Factory Method | ✅ Yes | ✅ Yes | A fixed algorithm where subclasses choose the product |
| 5. Registry-based | ✅ Yes | ❌ No | Types are added often, or come from config or plugins |

## Benefits
- Loose coupling between the client and the products.
- Easy to add new types (a new class, no edits to old code).
- All creation logic is in one place.

## Limitations
- It can create one extra subclass for every new product, so you get many small classes.
- Do not use it when there is only one type and it will not change. A plain `new` is simpler.
- If you need a group of matching objects, use Abstract Factory. If an object has many optional settings, use Builder.
- Keep the factory method simple. It should only create and return, with no heavy logic.
- It should return the interface (`Notification`), not a concrete class. Otherwise callers get tied to it again.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | The sending code would have an `if / else` for each channel (email, SMS, push). WhatsApp means editing that code again, and every other place that builds a notification. | You write `WhatsAppNotification` and `WhatsAppService`. `NotificationService.notifyUser` is not edited. |
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | `notifyUser` would call `new EmailNotification()` and so depend on concrete classes. | `notifyUser` depends on the `Notification` interface and calls `createNotification()`. Only the concrete services write `new`. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | One method both decides which notification to build and sends it. | Building is done by the concrete creators (`EmailService` and so on). `notifyUser` only uses the product. |

## Key notes
- **Factory Method vs Abstract Factory:** Factory Method makes one product, using inheritance. Abstract Factory makes a family of products, using an object.
- **Link to Template Method:** `notifyUser` is a fixed algorithm, and `createNotification` is the step the subclass fills in.
- **Real-world examples:** `Calendar.getInstance()`, `NumberFormat.getInstance()`, `Collection.iterator()`, and `LoggerFactory.getLogger(...)`.
- **In an interview:** give the reason first: "so new types do not force edits to existing code". In problems like Notification System or Payment Gateway, pick the creator in one place (config or request), and keep the rest of the code on the interface.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
