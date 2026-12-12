# Proxy

## What is Proxy?
The Proxy design pattern is a structural design pattern that puts a stand-in object in front of the real object, with the same interface. The client talks to the proxy, and the proxy decides how and when to use the real object.

Instead of calling `RealReportService` directly, the client calls `ReportServiceProxy`. The proxy checks access, uses a cache and creates the real service only when it is needed.

## When to use it
- Creating the real object is costly, and you want to create it only when needed (`RealReportService`).
- You need to check access, keep a cache or log calls without changing the real class.
- The real object is on another machine.

## Real-life example: a report app
Imagine a company app that shows sales reports. `RealReportService` does the real work, but it is slow. It opens a database connection when it starts, and it takes time to build each report. Also, only admins are allowed to see reports.

The client does not call `RealReportService` directly. It calls `ReportServiceProxy`, which has the same `getReport()` method:
- When a guest (Ravi) asks for a report, the proxy says "ACCESS DENIED". The slow real service is never even started.
- When an admin (Asha) asks, the proxy creates `RealReportService` for the first time, builds the report and saves it in its cache.
- When Asha asks for the same report again, the proxy answers from the cache. The real service is not called.

Later, the company wants to log every request. You write one more class with the same `ReportService` interface and put it in front. The client and `RealReportService` do not change.

## Structure
![Proxy class structure](Diagrams/ClassStructure.png)
- Blue is the client, orange is the shared interface, green is the real object and purple is the proxy. Both the real object and the proxy follow `ReportService`, so the client cannot tell them apart. The proxy forwards the call to the real object when it decides to.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Subject (`ReportService`)**
   - The interface that the client uses.
   - Both the real service and the proxy follow it.
2. **Real subject (`RealReportService`)**
   - Does the real work.
   - It is slow and costly to create.
3. **Proxy (`ReportServiceProxy`)**
   - Has the same interface and holds a reference to the real subject.
   - Adds its own control around the call: checking access, caching and creating the real service late.
4. **Client (`Main`)**
   - Works only with the `ReportService` interface, so it cannot tell it is using a proxy.
5. **`User`**
   - A small helper class that says who is asking (name and whether they are an admin).

## Example
- [`Example/User.java`](Example/User.java): who is asking (name and whether they are an admin).
- [`Example/ReportService.java`](Example/ReportService.java): the shared interface.
- [`Example/RealReportService.java`](Example/RealReportService.java): the slow, real service.
- [`Example/ReportServiceProxy.java`](Example/ReportServiceProxy.java): the proxy. It denies non-admins, caches reports and creates the real service only on first use.
- [`Example/Main.java`](Example/Main.java): a guest is denied, an admin triggers the real work once, and the next request comes from the cache.

Output:
```
[Proxy] access denied for Ravi
ACCESS DENIED

[Real] starting up (slow, opens a database connection)
[Real] building report sales (slow)
Report sales data

[Proxy] served sales from cache
Report sales data
```

## Types of Proxy
A proxy is named by the **job it does**. The proxy in `Example/` mixes three jobs (protection, caching and virtual) to keep the example short. In real code, each job is usually its own proxy, as shown here. All of them follow `ReportService`.

### 1. Virtual proxy (create late)
```java
public class LazyReportService implements ReportService {
    private RealReportService real;                      // not created yet

    @Override
    public String getReport(User user, String reportId) {
        if (real == null) {
            real = new RealReportService();              // created on the first call only
        }
        return real.getReport(user, reportId);
    }
}
```
**Explanation**
- Creates the costly real object only when it is first needed.

**Advantages:** saves time and memory when the object is never used.

**Disadvantages:** the first call is slow. The `if (real == null)` check is not safe when many threads call it at the same time (use a lock or a holder class, see Singleton).

**Use case:** objects that are slow to build or load (large images, database connections, big files).

### 2. Protection proxy (check access)
```java
public class ProtectedReportService implements ReportService {
    private final ReportService real;

    public ProtectedReportService(ReportService real) {
        this.real = real;
    }

    @Override
    public String getReport(User user, String reportId) {
        if (!user.isAdmin()) {
            return "ACCESS DENIED";
        }
        return real.getReport(user, reportId);
    }
}
```
**Explanation**
- Checks who is calling before it passes the call on.

**Advantages:** the real class has no security code in it.

**Disadvantages:** one more layer on every call.

**Use case:** permissions and roles.

### 3. Caching proxy (remember results)
```java
import java.util.HashMap;
import java.util.Map;

public class CachingReportService implements ReportService {
    private final ReportService real;
    private final Map<String, String> cache = new HashMap<>();

    public CachingReportService(ReportService real) {
        this.real = real;
    }

    @Override
    public String getReport(User user, String reportId) {
        return cache.computeIfAbsent(reportId, id -> real.getReport(user, id));
    }
}
```
**Explanation**
- Keeps answers it has already seen and returns them without calling the real object.
- Warning: this cache ignores the user. It must not be placed in front of the protection proxy, or it could hand a cached report to someone who is not allowed to see it.

**Advantages:** repeated requests are fast.

**Disadvantages:** the cache can return old data (stale). Decide when to clear it.

**Use case:** slow or costly calls whose answers do not change often.

### 4. Logging proxy (smart reference)
```java
public class LoggingReportService implements ReportService {
    private final ReportService real;

    public LoggingReportService(ReportService real) {
        this.real = real;
    }

    @Override
    public String getReport(User user, String reportId) {
        long start = System.nanoTime();
        try {
            return real.getReport(user, reportId);
        } finally {
            long ms = (System.nanoTime() - start) / 1_000_000;
            System.out.println("getReport(" + reportId + ") took " + ms + " ms");
        }
    }
}
```
**Explanation**
- Adds extra actions around each call: logging, timing, counting, or retrying.
- It is also called a "smart reference" proxy.

**Advantages:** you can measure and log without changing the real class.

**Disadvantages:** a small extra cost on every call.

**Use case:** monitoring and logging.

### 5. Remote proxy (the real object is on another machine)
```java
public class RemoteReportService implements ReportService {
    private final String baseUrl;

    public RemoteReportService(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    @Override
    public String getReport(User user, String reportId) {
        return httpGet(baseUrl + "/reports/" + reportId);    // hides the network call
    }

    private String httpGet(String url) {
        // send the request and return the response body (omitted)
        return "...";
    }
}
```
**Explanation**
- Looks like a local object, but each call goes over the network. The client never sees the HTTP or socket code.

**Advantages:** the client code is the same for local and remote objects.

**Disadvantages:** network calls are slow and can fail. You must handle timeouts and network errors.

**Use case:** REST or gRPC clients, Java RMI stubs, and database drivers.

### 6. Dynamic proxy (made at run time)
```java
import java.lang.reflect.Proxy;

ReportService real = new RealReportService();

ReportService logged = (ReportService) Proxy.newProxyInstance(
        ReportService.class.getClassLoader(),
        new Class<?>[] { ReportService.class },
        (proxy, method, args) -> {
            System.out.println("Calling " + method.getName());
            return method.invoke(real, args);                // forward to the real object
        });

logged.getReport(new User("Asha", true), "R-1");
```
**Explanation**
- So far each proxy was a class you wrote. Java can also **build a proxy while the program runs**, using `java.lang.reflect.Proxy`.
- One handler covers every method of the interface, so you do not write one proxy class per interface.

**Advantages:** write the extra behavior once and use it for many interfaces. This is how Spring AOP (`@Transactional`, `@Cacheable`) and Hibernate lazy loading work.

**Disadvantages:** harder to read and debug, and a little slower. The JDK version needs an interface (the tool CGLIB makes proxies of plain classes).

**Use case:** the same extra behavior (logging, transactions, security) for many interfaces.

### Comparison summary

| Type | Job | Best use case |
|---|---|---|
| 1. Virtual | Create the real object late | Saves time and memory |
| 2. Protection | Check access | Security |
| 3. Caching | Remember results | Speed |
| 4. Logging / smart reference | Add actions around a call | Monitoring |
| 5. Remote | Hide a network call | Distributed systems |
| 6. Dynamic | Build any of the above at run time | Avoid writing many proxy classes |

You can stack them, because each one has the same interface. For example: protection first, then caching, then the real object.

## Benefits
- Controls how the real object is used, without changing the real class or the client.
- Saves cost by creating a heavy object late, or by caching results.
- Keeps security, caching and logging out of the real class (Single Responsibility Principle).
- The client cannot tell a proxy from the real object.

## Limitations
- **More layers, more delay.** Each proxy adds a call, and a slow proxy slows every request.
- **Stale cache.** A caching proxy can return old data. Decide when to clear it.
- **Mixed jobs.** The example proxy does three things (check, cache, create late). In real code, split them into separate proxies so each has one job.
- **Thread safety.** Lazy creation (`if (real == null)`) is not safe when many threads call it at the same time. Use a lock or a holder class (see Singleton).
- **Same interface.** If the proxy has methods that the real object does not, the client cannot treat them the same. Keep it to the shared interface.
- Do not use it when you only need to add new behavior that the client sees (use Decorator), or only need to change the interface (use Adapter).
- Do not use it when the real object is cheap, always needed and open to everyone. A proxy only adds a layer.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | To add the admin check, the cache and late creation, you would edit `RealReportService`, or repeat them in every caller. | `ReportServiceProxy` wraps the real service. `RealReportService` is not edited. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | `RealReportService` would build reports and also check who is asking and keep a cache, so it changes for three reasons. | The real service only builds reports. The proxy handles access, the cache and when to create the real one. |
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | The client would call `RealReportService` directly, so it depends on a concrete, slow-to-create class. | The client uses the `ReportService` interface and cannot tell whether it has the real service or the proxy. |

## Key notes
- **Name the kind of proxy** you mean (virtual, protection, caching, remote). Interviewers like this.
- **Know the look-alikes:** Proxy keeps the same interface and controls access. Decorator keeps the same interface and adds behavior. Adapter changes the interface. Facade makes a simpler interface for many classes.
- **Proxy vs Decorator:** the difference is intent. A proxy usually manages the life and access of the real object, while a decorator is stacked by the client to add features.
- **Real-world examples:**
  - Spring AOP and Hibernate lazy loading: they create proxy objects at run time
  - `java.lang.reflect.Proxy` (dynamic proxies)
  - Java RMI and gRPC client stubs (remote proxies)
  - A reverse proxy or API gateway in front of servers, such as a load balancer
  - Image placeholders that load the real picture only when it scrolls into view
- **In LLD problems:** a protection proxy fits Auth and RBAC, a caching proxy fits a thread-safe cache, and a reverse proxy fits a load balancer.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
