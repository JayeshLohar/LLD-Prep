# Object Pool

## What is Object Pool?
The Object Pool design pattern is a common design pattern (a creational one in spirit) that keeps a set of ready-made objects, lends them out when needed and takes them back when they are done, instead of creating and destroying a new object every time.

Instead of writing `new Connection()` for every query, you ask the pool with `pool.acquire()`, use the connection and give it back with `pool.release(connection)`.

## When to use it
- Creating an object is slow or costly (a database connection, a thread, a large buffer).
- Many short uses need the same kind of object, one after another.
- You want to limit how many of them exist at the same time.

## Real-life example: database connections
Opening a database connection is slow. A web app that opens a new connection for every request wastes time, and under load it can open so many that the database refuses new ones.

With the pattern, `ConnectionPool` creates a fixed number of `Connection` objects at start (two in the example). A request calls `acquire()` and gets one that is already open. When the request is done, it calls `release(...)` and the same connection goes back to the pool for the next request. In `Main`, `first == second` prints `true`, which shows that the second request got the very same object.

If every connection is in use, `acquire()` has nothing to give. This pool throws an exception. A real pool would usually make the caller wait for a free one, or open a new one up to a limit.

Later, the app needs more capacity. You change one number, the pool size. No other code changes.

## Structure
![Object Pool class structure](Diagrams/ClassStructure.png)
- Blue is the pool, green is the pooled object and purple is the client. `ConnectionPool` holds many `Connection` objects, and the client borrows and returns them.

This is how one connection travels:

![Borrow and return](Diagrams/BorrowAndReturn.png)
- The pool creates the objects once, lends one with `acquire()` and takes it back with `release()`.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Pooled object (`Connection`)**
   - The costly object that is created once and reused.
2. **Pool (`ConnectionPool`)**
   - Creates the objects, keeps the free ones in a `Deque`, and has `acquire()` and `release()`.
3. **Client (`Main`)**
   - Borrows an object, uses it and gives it back.

## Example
- [`Example/Connection.java`](Example/Connection.java): the pooled object. Its constructor prints a line, to stand in for slow creation.
- [`Example/ConnectionPool.java`](Example/ConnectionPool.java): the pool.
- [`Example/Main.java`](Example/Main.java): borrows, returns and reuses a connection, then drains the pool.

Output:
```
Created connection #1
Created connection #2
---
Connection #2 runs: SELECT 1
Connection #2 runs: SELECT 2
Same object reused: true
---
Pool is empty: No connection available
```

## Types of Object Pool
The idea is always "reuse objects instead of making new ones". There are two common ways to handle an empty pool. The code in `Example/` uses type 1.

### 1. Fixed-size pool
```java
public Connection acquire() {
    if (available.isEmpty()) {
        throw new IllegalStateException("No connection available");
    }
    return available.pop();
}
```
**Explanation**
- The pool never grows. When it is empty, the caller gets an error. This is the style in `Example/`.

**Advantages:** simple, and the number of objects is strictly limited.

**Disadvantages:** callers fail when the pool is busy.

**Use case:** a hard limit, such as a licence or a database with few connections.

### 2. Blocking pool
```java
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class BlockingConnectionPool {
    private final BlockingQueue<Connection> available;

    public BlockingConnectionPool(int size) {
        available = new ArrayBlockingQueue<>(size);
        for (int i = 1; i <= size; i++) {
            available.add(new Connection(i));
        }
    }

    public Connection acquire() throws InterruptedException {
        return available.take();            // waits until one is free
    }

    public void release(Connection connection) {
        available.add(connection);
    }
}
```
**Explanation**
- When the pool is empty, `acquire()` waits until another thread releases one. A `BlockingQueue` also makes the pool safe to share between threads.

**Advantages:** callers wait instead of failing, and it is thread-safe.

**Disadvantages:** a caller that never releases can block everyone else for ever.

**Use case:** web servers and thread pools shared by many threads.

### Comparison summary
| Type | When the pool is empty | Thread-safe? | Best use case |
|---|---|---|---|
| 1. Fixed-size | Throws an error | ❌ Not in the example | Simple, hard limit |
| 2. Blocking | Waits for a free object | ✅ Yes | Shared by many threads |

## Benefits
- It saves time, because costly objects are created once and reused.
- It limits resource use, because the pool has a fixed size.
- Performance is steady, because there are no creation spikes under load.

## Limitations
- Do not use it for cheap objects. In modern Java, plain `new` is fast and the garbage collector handles short-lived objects well, so a pool can be slower and more complex.
- **Objects must be reset.** A returned object may still hold the old state (a half-finished transaction), so clean it before it is reused.
- **Leaks.** If a caller forgets `release()`, the pool slowly runs dry. Use `try / finally` around every use.
- **Use after release.** A caller that keeps using an object after releasing it may clash with the next borrower.
- **Thread safety.** The example is single-threaded. A shared pool needs a thread-safe structure, such as a `BlockingQueue`.
- Do not confuse it with Singleton: a Singleton is exactly one object, while a pool manages many interchangeable ones (and the pool itself is often a singleton).

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [DRY](../../../Principles/DryKissYagni/DRY/) | Every caller repeats the same code: create a `Connection`, set it up, close it. | `ConnectionPool` does it once, and callers only `acquire()` and `release(...)`. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | Callers also have to manage the life and the number of connections. | `ConnectionPool` owns creating, lending and limiting. Callers only use a connection. |

This pattern is mainly about speed and limiting a costly resource, not about SOLID. The two rows above are a side effect.

## Key notes
- **The key line:** "borrow, use, give back".
- **Look-alikes:** Flyweight shares one object between many users at the same time, while Object Pool lends each object to one user at a time. Prototype copies an object to make a new one, while a pool reuses one that exists. Factory Method creates, while a pool recycles.
- **Real-world examples:** database connection pools (HikariCP, Apache DBCP), thread pools (`ExecutorService`), HTTP client connection pools.
- **In an interview:** say what is costly, show `acquire()` and `release()`, and mention the `try / finally` rule and what happens when the pool is empty. Good fits in LLD problems: a thread pool or task executor, a connection pool, a parking lot's spots.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
