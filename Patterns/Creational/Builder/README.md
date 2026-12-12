# Builder

## What is Builder?
The Builder design pattern is a creational design pattern that lets you create a complex object step by step, instead of with one long constructor. You set only the values you need, then call `build()` to get the finished object.

The builder can also check the values once, so a broken object is never created.

Instead of one long constructor like `new CalendarEvent("Review", start, end, null, null, "Room 4", true)`, you write `.title(...)`, `.location(...)`, `.build()`. Every value has a name.

## When to use it
- An object has many fields and most of them are optional (a `CalendarEvent` with title, time, location and attendees).
- A constructor with many parameters is hard to read, and you cannot tell what each value means.
- You want the object to be immutable (no setters) and checked once, in `build()`, so a broken object can never exist.

## Real-life example: a calendar event
Imagine a calendar app. A daily standup only needs a title and a start and end time. A design review also has a location and a list of attendees.

With one big constructor, you would write `null` for everything you do not need, and nobody can tell what each value means. With setters, the event would be half-built for a while.

With the builder, you write only what you need:
`new CalendarEvent.Builder().title("Daily standup").start(...).end(...).build()`.
For the review, you add `.location("Room 4")` and `.attendee("Asha")`. When you call `build()`, it checks that the title and times are there and that the end is after the start. An invalid event is rejected before it exists.

Later, you want a reminder on each event. You add one `reminder(...)` method to the builder. Calls that do not use it do not change.

## Structure
![Builder class structure](Diagrams/ClassStructure.png)
- Blue is the client, orange is the builder and green is the product. The client sets the values on the builder, then calls `build()`, which checks them and returns the finished product.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Product (`CalendarEvent`)**
   - The complex object. Its constructor is private, so only the builder can create it.
   - All its fields are `final`, so it cannot change after it is built.
2. **Builder (`CalendarEvent.Builder`)**
   - Holds the values and has one method for each field. Each returns `this`, so calls can be chained.
   - Has a `build()` method that checks the values and creates the product.
3. **Client (`Main`)**
   - Uses the builder and never calls the product's constructor.
4. **Director (optional, not used here)**
   - A class that knows a fixed recipe, such as "a weekly meeting", and calls the builder in the right order. See type 1 below.

## Example
- [`Example/CalendarEvent.java`](Example/CalendarEvent.java): the product and its nested `Builder`, which checks the values in `build()`.
- [`Example/Main.java`](Example/Main.java): builds a simple event, a full event, and shows an invalid one being rejected.

Output:
```
Daily standup | 2026-12-14T09:30 to 2026-12-14T09:45 | location: none | attendees: []
Design review | 2026-12-15T14:00 to 2026-12-15T15:00 | location: Room 4 | attendees: [Asha, Ravi]
Rejected: start and end are required
```

## Types of Builder
The word "builder" covers four common styles. The code in `Example/` uses type 2.

### 1. Classic GoF Builder with a Director
```java
public interface ReportBuilder {
    void addTitle(String title);
    void addLine(String line);
    String getResult();
}

public class TextReportBuilder implements ReportBuilder {
    private final StringBuilder out = new StringBuilder();

    public void addTitle(String title) { out.append(title.toUpperCase()).append("\n"); }
    public void addLine(String line)   { out.append("- ").append(line).append("\n"); }
    public String getResult()          { return out.toString(); }
}

public class HtmlReportBuilder implements ReportBuilder {
    private final StringBuilder out = new StringBuilder();

    public void addTitle(String title) { out.append("<h1>").append(title).append("</h1>"); }
    public void addLine(String line)   { out.append("<p>").append(line).append("</p>"); }
    public String getResult()          { return out.toString(); }
}

public class ReportDirector {
    public void buildMonthlyReport(ReportBuilder builder) {
        builder.addTitle("Monthly report");
        builder.addLine("Orders: 120");
        builder.addLine("Returns: 4");
    }
}
// director.buildMonthlyReport(new HtmlReportBuilder());  -> HTML
// director.buildMonthlyReport(new TextReportBuilder());  -> plain text
```
**Explanation**
- Here the **same steps** can build **different products**.
- A builder interface lists the steps. Each concrete builder builds its own kind of result.
- A **director** (a class that knows the order of the steps) runs them.

**Advantages:** the recipe (director) is separate from the result (builder). One recipe, many outputs.

**Disadvantages:** more classes. Use it only when you really have different products from the same steps.

**Use case:** one recipe must produce several formats (text, HTML, PDF).

### 2. Fluent (nested static) Builder, the Effective Java style
```java
CalendarEvent event = new CalendarEvent.Builder()
        .title("Design review")
        .start(LocalDateTime.of(2026, 12, 15, 14, 0))
        .end(LocalDateTime.of(2026, 12, 15, 15, 0))
        .location("Room 4")
        .attendee("Asha")
        .build();
```
**Explanation**
- The builder is a static class inside the product. Each setter returns `this` so calls can be chained.
- `build()` checks the values and creates an immutable product. This is the style in `Example/CalendarEvent.java`.

**Advantages:** the most common style in Java. Readable, and there is no director.

**Disadvantages:** the builder repeats every field of the product.

**Use case:** the default choice for an object with many optional fields.

### 3. Step (staged) Builder
```java
public class Pizza {
    private final String size;
    private final String crust;
    private final boolean extraCheese;

    private Pizza(String size, String crust, boolean extraCheese) {
        this.size = size;
        this.crust = crust;
        this.extraCheese = extraCheese;
    }

    public static SizeStep builder() {
        return new Steps();
    }

    public interface SizeStep  { CrustStep size(String size); }
    public interface CrustStep { OptionalStep crust(String crust); }
    public interface OptionalStep {
        OptionalStep extraCheese();
        Pizza build();
    }

    private static class Steps implements SizeStep, CrustStep, OptionalStep {
        private String size;
        private String crust;
        private boolean extraCheese;

        public CrustStep size(String size)      { this.size = size; return this; }
        public OptionalStep crust(String crust) { this.crust = crust; return this; }
        public OptionalStep extraCheese()       { this.extraCheese = true; return this; }
        public Pizza build()                    { return new Pizza(size, crust, extraCheese); }
    }
}
// Pizza p = Pizza.builder().size("LARGE").crust("THIN").extraCheese().build();
// Pizza.builder().crust("THIN");   // does not compile: size() must come first
```
**Explanation**
- Each step returns a **different interface**, so the compiler forces the order and the required fields.
- You cannot call `build()` until the required steps are done.

**Advantages:** a forgotten required field becomes a compile error, not a run-time error.

**Disadvantages:** more interfaces. Worth it only when the order or required fields really matter.

**Use case:** order or required fields must never be missed.

### 4. Generated builders (Lombok `@Builder`, Java records)
```java
import lombok.Builder;

@Builder
public class Address {
    private final String street;
    private final String city;
    private final String zip;
}
// Address a = Address.builder().street("MG Road").city("Pune").zip("411001").build();
```
**Explanation**
- Let a tool write the builder for you.
- A Java `record` gives you an immutable class with a constructor, but still no builder or default values. Many teams pair a record with Lombok `@Builder`, or write a small builder by hand.

**Advantages:** no boilerplate (repeated code).

**Disadvantages:** needs a library (Lombok), and the generated code is hidden. In an interview, write the builder by hand to show you understand it.

**Use case:** you want less code in a real project.

### Comparison summary

| Type | Different products from the same steps? | Compile-time safety for required fields? | Best use case |
|---|---|---|---|
| 1. Classic + Director | ✅ Yes | ❌ No | One recipe must produce several formats |
| 2. Fluent nested | ❌ No | ❌ No (check in `build()`) | The default choice for many optional fields |
| 3. Step builder | ❌ No | ✅ Yes | Order or required fields must never be missed |
| 4. Lombok / generated | ❌ No | ❌ No | You want less code in a real project |

## Benefits
- The code is readable: every value has a name.
- The result can be immutable (no setters).
- All checks happen in one place, `build()`, so an invalid object can never exist.
- The same steps can produce different results (different products or settings).
- It avoids the "telescoping constructor" problem (one constructor for each mix of fields).

## Limitations
- It adds extra code: a second class and one method per field. Tools like Lombok `@Builder` or Java records with a helper can generate it.
- A required field can be forgotten, and the error only shows at run time. Check in `build()` and throw a clear message, or use a "step builder" that forces the order.
- Reusing one builder for many objects can leak values from one object to the next. Create a new builder each time, and copy lists in the constructor (as the example does).
- Do not use it when the object has two or three required fields. A normal constructor is clearer (KISS).
- Do not use it when all fields are always set together. A builder adds code and no benefit.
- Use a Factory instead when the question is "which class", not "which settings".

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | With one constructor per combination (title only, title and location, title and attendees and so on), adding `reminder` means a new overload or a changed signature. Every caller that uses the old signature has to be edited. | You add one `reminder(...)` method to `CalendarEvent.Builder`. Calls that do not use it stay the same. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | The rules for a valid event (the title is required, the end is after the start) end up in the constructor or are spread over the callers, mixed with the data. | The checks live in `build()`. `CalendarEvent` only holds the final data, and its constructor is private. |
| [DRY](../../../Principles/DryKissYagni/DRY/) | Each overloaded constructor repeats the same field assignments and defaults. | `Builder` sets each field in one method and creates the event in one place. |

## Key notes
- **Real-world examples:** `StringBuilder`, `java.net.http.HttpRequest.newBuilder()`, `Stream.builder()`, `Locale.Builder`, Lombok `@Builder`, and the builders in libraries such as Protobuf and OkHttp.
- **Not the same as a fluent interface:** method chaining is just how the builder is used. It is not the pattern itself.
- **In an interview:** start with the problem: "a constructor with many optional arguments is unreadable and easy to get wrong". Show the benefits in one breath: readable code, immutable result, validation in one place.
- Know the difference from Factory: Factory decides which class to make in one call. Builder makes one complex object over many calls.
- Mention the Director and say why you often skip it: in Java, the caller usually acts as the director.
- In problems like Calendar or Jira, use a builder for the main entity (event, task) and keep the fields that never change inside it.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
