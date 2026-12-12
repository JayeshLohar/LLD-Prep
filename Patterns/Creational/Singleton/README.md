# Singleton

## What is Singleton?
The Singleton design pattern is a creational design pattern that makes sure a class has only one object for the whole program, and gives everyone one place to get it.

Nobody creates the object with `new`. Everybody asks the class for "the" instance.

Instead of calling `new AppConfig()` in many places, every part of the program calls `AppConfig.getInstance()` and gets the same object.

## When to use it
- Two objects would be wrong or wasteful (app configuration, a logger, a connection pool).
- Many parts of the program must share the same object and the same data.
- You want one clear place to get that object.

## Real-life example: app configuration
Imagine an app that has one setting, the environment: "dev" while testing and "prod" when it is live.

Many classes need to read this setting: the login code, the payment code, the logger. They must all see the same value. If each class made its own `AppConfig`, one copy could say "prod" and another could still say "dev".

With Singleton, the `AppConfig` class creates itself once. Every class calls `AppConfig.getInstance()`. When one class sets the environment to "prod", all the others see "prod" at once.

Later, you add a new setting, for example a timeout. You add one field to `AppConfig`. The classes that call `getInstance()` do not change.

## Structure
![Singleton class structure](Diagrams/ClassStructure.png)

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

This picture shows what happens when two threads (two lines of work running at the same time) call `getInstance()`:

![How getInstance() works with two threads](Diagrams/GetInstanceFlow.png)

## Components
1. **Singleton (`AppConfig`)**
   - The class that controls its own creation.
   - Its constructor is `private`, so no other class can call `new AppConfig()`.
2. **Holder class (`AppConfig.Holder`)**
   - A private inner class that holds the one instance.
   - It is loaded only on the first call, and the JVM makes that loading thread-safe.
3. **Access point (`getInstance()`)**
   - A `static` method. It is the only way to get the object.
4. **Client (`Main`)**
   - Any code that calls `AppConfig.getInstance()` instead of `new`.

## Example
- [`Example/AppConfig.java`](Example/AppConfig.java): the singleton, with a private constructor, a holder class and one access point.
- [`Example/Main.java`](Example/Main.java): runs the example and shows that every caller gets the same instance.

Output (the number is a memory id, so it will be different on your machine, and `T1` and `T2` can print in either order):
```
prod
true
T2 -> 1875945491
T1 -> 1875945491
```
`prod` shows that `second` sees the change made through `first`. `true` shows they are the same object. Both threads print the same number, so they got the same instance.

## Types of Singleton
There is more than one way to write a Singleton. They differ in two things: **when** the object is created (at start, or at first use) and **how safe** it is when many threads call it. The code in `Example/` uses type 6 (the holder class). The rest are here so you know them all.

**Two words used below:**
- **Eager** means the object is created early, when the class is loaded, even if nobody uses it.
- **Lazy** means the object is created late, only when someone asks for it the first time.

### 1. Eager initialization
```java
public class EagerSingleton {
    private static final EagerSingleton INSTANCE = new EagerSingleton();

    private EagerSingleton() { }

    public static EagerSingleton getInstance() {
        return INSTANCE;
    }
}
```
**Explanation**
- The instance is created when the class loads.
- The JVM guarantees that class loading is thread-safe, so no lock is needed.

**Advantages:** the simplest, and thread-safe.

**Disadvantages:** the object is created even if it is never used. Not good if it is heavy (opens files or connections).

**Use case:** a light object that the app always needs (for example, a constants manager).

### 2. Static block initialization
```java
public class StaticBlockSingleton {
    private static final StaticBlockSingleton INSTANCE;

    static {
        try {
            INSTANCE = new StaticBlockSingleton();
        } catch (Exception e) {
            throw new RuntimeException("Could not create the singleton", e);
        }
    }

    private StaticBlockSingleton() { }

    public static StaticBlockSingleton getInstance() {
        return INSTANCE;
    }
}
```
**Explanation**
- Same as eager, but the object is created inside a `static` block.
- Use it when creation can throw an exception and you want to handle it.

**Advantages:** thread-safe, and you can handle errors.

**Disadvantages:** still eager.

**Use case:** an eager singleton whose creation can fail (for example, it reads a file).

### 3. Lazy initialization (not thread-safe)
```java
public class LazySingleton {
    private static LazySingleton instance;

    private LazySingleton() { }

    public static LazySingleton getInstance() {
        if (instance == null) {
            instance = new LazySingleton();
        }
        return instance;
    }
}
```
**Explanation**
- The instance is created on the first call to `getInstance()`.

**Advantages:** nothing is created until it is needed. Easy to write.

**Disadvantages:** **not safe with threads.** Two threads can both see `instance == null` and each create one.

**Use case:** single-threaded code only. Otherwise, do not use it.

### 4. Thread-safe Singleton (`synchronized`)
```java
public class SynchronizedSingleton {
    private static SynchronizedSingleton instance;

    private SynchronizedSingleton() { }

    public static synchronized SynchronizedSingleton getInstance() {
        if (instance == null) {
            instance = new SynchronizedSingleton();
        }
        return instance;
    }
}
```
**Explanation**
- `synchronized` on the method lets only one thread enter at a time.

**Advantages:** lazy and thread-safe, and very easy to read.

**Disadvantages:** **slow.** Every call takes the lock, even long after the object exists. The lock is only needed the first time.

**Use case:** small apps where speed is not important.

### 5. Double-checked locking (DCL)
```java
public class DclSingleton {
    private static volatile DclSingleton instance;

    private DclSingleton() { }

    public static DclSingleton getInstance() {
        if (instance == null) {                       // 1st check: no lock (fast path)
            synchronized (DclSingleton.class) {
                if (instance == null) {               // 2nd check: with the lock
                    instance = new DclSingleton();
                }
            }
        }
        return instance;
    }
}
```
**Explanation**
- Check for `null` first, without a lock. Lock and check again only if it is `null`. After the first creation, calls skip the lock.
- Why check twice? Two threads can pass the first check together. The second check stops the second thread from creating another object once it gets the lock.
- **`volatile` is required.** Without it, a thread can see a half-built object, because the JVM may reorder the steps of `new` (allocate memory, assign the reference, run the constructor).

**Advantages:** lazy, thread-safe and fast after the first call.

**Disadvantages:** easy to get wrong.

**Use case:** multi-threaded apps where `getInstance()` is called very often.

### 6. Bill Pugh Singleton (static inner holder class)
```java
public class HolderSingleton {

    private HolderSingleton() { }

    private static class Holder {
        private static final HolderSingleton INSTANCE = new HolderSingleton();
    }

    public static HolderSingleton getInstance() {
        return Holder.INSTANCE;
    }
}
```
**Explanation**
- The instance lives inside a private static inner class.
- That inner class is loaded only when `getInstance()` first touches it, and the JVM makes class loading thread-safe.

**Advantages:** lazy, thread-safe, no locks and no `volatile`.

**Disadvantages:** nothing big. It cannot take constructor arguments, and it can still be broken by reflection and serialization (see below).

**Use case:** the usual best choice for a normal class.

### 7. Enum Singleton
```java
public enum EnumSingleton {
    INSTANCE;

    public void doWork() {
        System.out.println("Working in " + this);
    }
}
// Use it: EnumSingleton.INSTANCE.doWork();
```
**Explanation**
- An `enum` with one value. The JVM guarantees one instance.

**Advantages:** thread-safe, and the only type that is safe against both reflection and serialization. The shortest code.

**Disadvantages:** it cannot extend another class (an enum can still implement interfaces). It is created when the enum is first used, and it is less familiar to some readers.

**Use case:** the most robust choice, for example global configuration.

### Comparison summary

| Type | Lazy? | Thread-safe? | Speed of `getInstance()` | Safe from reflection / serialization? |
|---|---|---|---|---|
| 1. Eager | ❌ No | ✅ Yes | ✅ Fast | ❌ No |
| 2. Static block | ❌ No | ✅ Yes | ✅ Fast | ❌ No |
| 3. Lazy (basic) | ✅ Yes | ❌ **No** | ✅ Fast | ❌ No |
| 4. `synchronized` | ✅ Yes | ✅ Yes | ❌ Slow (lock every call) | ❌ No |
| 5. Double-checked locking | ✅ Yes | ✅ Yes (needs `volatile`) | ✅ Fast | ❌ No |
| 6. Bill Pugh (holder) | ✅ Yes | ✅ Yes | ✅ Fast | ❌ No |
| 7. Enum | ✅ Yes, at first use | ✅ Yes | ✅ Fast | ✅ **Yes** |

### How a Singleton can be broken, and the fix
Types 1 to 6 can still end up with two instances:
- **Reflection:** code can call the private constructor with `setAccessible(true)`. Fix: throw an exception in the constructor if an instance already exists.
- **Serialization:** reading a saved object from a file builds a new object. Fix: add a `readResolve()` method that returns the existing instance.
- **Cloning:** if the class implements `Cloneable`, `clone()` makes a copy. Fix: do not implement `Cloneable`, or make `clone()` throw.

```java
import java.io.Serializable;

public class SafeSingleton implements Serializable {
    private static final SafeSingleton INSTANCE = new SafeSingleton();

    private SafeSingleton() {
        if (INSTANCE != null) {                       // blocks a second call through reflection
            throw new IllegalStateException("Use getInstance()");
        }
    }

    public static SafeSingleton getInstance() {
        return INSTANCE;
    }

    protected Object readResolve() {                  // blocks a second copy through deserialization
        return INSTANCE;
    }
}
```
An `enum` Singleton needs none of this, which is why many people prefer it.

## Benefits
- Exactly one object, so there are no copies that disagree with each other (one says "prod", another says "dev").
- One access point. You do not have to pass the object through every method.
- It saves resources when creating the object is costly (a connection pool, for example).

## Limitations
- **Not thread-safe by default:** the quick `if (instance == null) instance = new ...` can create two objects when threads race. Use the holder class, an `enum`, or `synchronized`.
- **Hard to test:** code that calls `getInstance()` directly cannot easily use a fake. Prefer to inject the instance (see Dependency Injection).
- **Hidden dependencies:** callers do not show in their constructor that they need the singleton.
- **Serialization and reflection** can create a second instance. An `enum` singleton is safe against both.
- **One per class loader**, not one per application, in some environments.
- Do not use it only to avoid passing an object around. That is a global variable in disguise.
- Do not use it when you need different instances in tests or in different modules.
- Do not use it for an object that holds changing state that many threads update. It becomes a shared bottleneck.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [DRY](../../../Principles/DryKissYagni/DRY/) | Each class makes its own `AppConfig`, so the same setting is held in many copies, and one can say "prod" while another still says "dev". | There is one `AppConfig`. Every class calls `getInstance()` and sees the same value. |

Singleton is the weakest fit for the SOLID principles, and it also bends two of them. `AppConfig` both holds the settings and controls its own creation, which strains SRP. A global `getInstance()` hides what a class needs, so it works against DIP, and it makes tests harder (see Limitations). Its real value is the rule "exactly one instance". Many teams get the same result with [Dependency Injection](../../Others/DependencyInjection/) and a single object created at start-up.

## Key notes
- **Real-world examples:** `java.lang.Runtime.getRuntime()`, logger factories, app-wide config objects, connection pool managers and caches. Spring beans are singletons by default, but the container controls them, not a static field.
- **In an interview:** know the ways to write it: eager, lazy with `synchronized`, double-checked locking (needs `volatile`), the holder class (Bill Pugh), and `enum`.
- The best simple answer in Java: the holder class, or an `enum` with one value.
- Mention the weaknesses before the interviewer does: global state and hard testing.
- Say that in real projects you let a DI container manage one instance instead of writing the pattern by hand.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
