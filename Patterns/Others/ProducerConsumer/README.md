# Producer-Consumer

## What is Producer-Consumer?
The Producer-Consumer design pattern is a common concurrency design pattern where one or more threads (producers) create work and put it in a shared queue, and one or more other threads (consumers) take work from that queue and process it.

Instead of `Producer` calling `Consumer` directly and waiting for it to finish, the two only share a `BlockingQueue<Order>`. The producer does `queue.put(order)`, and the consumer does `queue.take()`.

## When to use it
- Some code creates work faster or slower than other code can process it, and you do not want them to wait for each other.
- You want to split "making the work" from "doing the work", and run them on different threads.
- You want to smooth out bursts: the queue holds the extra work until a consumer is free.

## Real-life example: orders in a kitchen
Think of a restaurant. Waiters (producers) write down orders, and cooks (consumers) cook them. The waiter does not stand next to the cook and wait. The waiter puts the ticket on a rail, and the cook takes the next ticket when ready.

In the code, `Producer` creates `Order-1` to `Order-5` and puts each one in a queue. `Consumer` takes them one by one. The queue is small on purpose (capacity 2). If it is full, `put()` makes the producer wait. If it is empty, `take()` makes the consumer wait. You do not write any `wait()` or `notify()` yourself, because `BlockingQueue` does it for you.

When there is no more work, the producer puts a special `Order.POISON` in the queue. When the consumer takes it, it knows to stop. This is called a poison pill.

Later, the shop gets busy. You start a second `Consumer` on the same queue. `Producer` and the queue do not change.

## Structure
![Producer-Consumer class structure](Diagrams/ClassStructure.png)
- Green are the producer and the consumer, orange is the shared queue and purple is the item that travels. Both threads know the queue, and never each other.

This is how the work moves in the example:

![Queue flow](Diagrams/QueueFlow.png)
- The producer puts items in, and the consumer takes them out in the same order (first in, first out). Each side waits when the queue is full or empty.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Producer (`Producer`)**
   - Creates orders and calls `queue.put(...)`.
   - At the end, it puts the poison pill.
2. **Shared queue (`BlockingQueue<Order>`)**
   - Holds the orders between the two sides.
   - It is thread-safe, and it blocks `put()` when full and `take()` when empty.
3. **Consumer (`Consumer`)**
   - Calls `queue.take()` in a loop, and processes each order.
   - It stops when it takes the poison pill.
4. **Item (`Order`)**
   - The work that travels. It also holds the special `POISON` marker.
5. **Client (`Main`)**
   - Creates the queue, starts both threads and waits for them with `join()`.

## Example
- [`Example/Order.java`](Example/Order.java): the item, with the poison pill.
- [`Example/Producer.java`](Example/Producer.java): puts five orders in the queue, then the poison pill.
- [`Example/Consumer.java`](Example/Consumer.java): takes orders until it sees the poison pill.
- [`Example/Main.java`](Example/Main.java): starts both threads, waits for them, then prints what was produced and consumed.

Output:
```
Produced: [Order-1, Order-2, Order-3, Order-4, Order-5]
Consumed: [Order-1, Order-2, Order-3, Order-4, Order-5]
Same order: true
```
The lines are printed after `join()`, so they do not depend on how the threads were scheduled.

## Types of Producer-Consumer
The idea is always "a queue sits between the producer and the consumer". There are two common ways to build it in Java. The code in `Example/` uses type 1.

### 1. Ready-made BlockingQueue
```java
BlockingQueue<Order> queue = new ArrayBlockingQueue<>(2);

queue.put(order);          // producer: waits if full
Order next = queue.take(); // consumer: waits if empty
```
**Explanation**
- You use a class from `java.util.concurrent`. The waiting and the locking are done for you. This is the style in `Example/`.

**Advantages:** short, safe and well tested. You can set a limit on the queue size.

**Disadvantages:** you get the behavior the class gives you, and you do not control the details.

**Use case:** almost every real program.

### 2. Hand-written queue with `wait` and `notify`
```java
public class OrderBuffer {
    private final Queue<Order> items = new LinkedList<>();
    private final int capacity = 2;

    public synchronized void put(Order order) throws InterruptedException {
        while (items.size() == capacity) {
            wait();                      // full: wait for a consumer
        }
        items.add(order);
        notifyAll();                     // wake up waiting consumers
    }

    public synchronized Order take() throws InterruptedException {
        while (items.isEmpty()) {
            wait();                      // empty: wait for a producer
        }
        Order order = items.remove();
        notifyAll();                     // wake up waiting producers
        return order;
    }
}
```
**Explanation**
- You write the locking and the waiting yourself, with `synchronized`, `wait()` and `notifyAll()`.

**Advantages:** you see exactly how it works, and you can change the rules.

**Disadvantages:** easy to get wrong (a missed `notify`, or `if` instead of `while`), and slower to write.

**Use case:** teaching, and interviews that ask you to build the queue yourself.

### Comparison summary
| Type | Who does the waiting? | Easy to get right? | Best use case |
|---|---|---|---|
| 1. Ready-made `BlockingQueue` | The library | ✅ Yes | Real programs |
| 2. Hand-written `wait`/`notify` | You | ❌ No | Teaching, "build it yourself" interviews |

## Benefits
- The producer and the consumer are separate. Each one can change or be replaced without the other.
- A slow consumer does not block the producer, until the queue is full.
- A bounded queue gives you back-pressure: a fast producer is slowed down instead of using all the memory.
- You can add more consumers (or producers) to get more throughput.

## Limitations
- Do not use it when the work is tiny and the caller needs the result straight away. A normal method call is simpler.
- **An unbounded queue can run out of memory** if the producer is faster than the consumers. Prefer a bounded queue.
- **Stopping needs a plan.** With many consumers, you need one poison pill for each, or another way to say "done".
- **Order is only guaranteed per queue.** With several consumers, work is taken in order but may finish in a different order.
- **Hard to debug.** Bugs depend on timing, so they may show up only sometimes.
- **Lost work on a crash.** An in-memory queue is gone when the program stops. Use a message broker if work must survive.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | `Producer` would also have to know how orders are processed and when the other side is ready, so it would call `Consumer` directly or manage its own `wait()` and `notify()`. | `Producer` only creates orders and `Consumer` only handles them. The queue does the waiting. |
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | A second consumer, or a different producer, means editing the code that calls it. | You start a second `Consumer` on the same queue. `Producer` and the queue do not change. |

This pattern is mainly about safe, loosely coupled work between threads, not about SOLID. The rows above are a side effect.

## Key notes
- **The key line:** "producers put work in a shared queue, consumers take it out, and the queue does the waiting".
- **Look-alikes:** Observer pushes a change to all listeners straight away, while Producer-Consumer lets each item be taken by only one consumer, later. Command is often what travels in the queue. Thread pools are a producer-consumer where the consumers are worker threads.
- **Real-world examples:** `ExecutorService` with its work queue, message systems such as Kafka, RabbitMQ and SQS, logging libraries that write on a background thread, web crawlers with a URL queue.
- **In an interview:** say "one `BlockingQueue` between the threads", and show a stop signal (the poison pill). If asked to build the queue, write the `wait`/`notifyAll` version with `while` loops. Good fits in LLD problems: task schedulers, thread pools, web crawlers, logging and notification pipelines.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
