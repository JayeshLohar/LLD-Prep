# Template Method

## What is Template Method?
The Template Method design pattern is a behavioral design pattern that fixes the steps of an algorithm in a base class, and lets subclasses fill in some of those steps without changing the order.

Instead of copying the same flow (get the data, format it, print it) into every report class, you write the flow once in `ReportGenerator.generate()`. `SalesReport` and `InventoryReport` only provide the steps that differ.

## When to use it
- Several classes follow the same steps in the same order, but a few steps differ.
- You want to remove copied code from similar classes.
- You want to stop subclasses from changing the order of the steps, and let them change only the steps.

## Real-life example: a report generator
A company has several reports. Each one does the same thing: fetch the data, format it, print a header, print the body and maybe print a footer. Only the data and the format are different.

Without the pattern, `SalesReport` and `InventoryReport` each contain the full flow. The header code is copied twice, and a new report means copying it a third time. If the header changes, you must remember to edit every copy.

With the pattern, `ReportGenerator` owns the flow in `generate()`, which is `final` so nobody can reorder it. The steps that must differ (`fetchData`, `format`) are `abstract`, so each subclass has to provide them. `printHeader` is the same for all, so it stays in the base class. `printFooter` is a hook: it does nothing by default, and only `InventoryReport` overrides it to print a "Low stock" line.

Later, the company adds a `PayrollReport`. You write one class with two methods. The flow and the header are not copied.

## Structure
![Template Method class structure](Diagrams/ClassStructure.png)
- Orange is the abstract base class and green are the concrete classes. `SalesReport` and `InventoryReport` extend `ReportGenerator`, so the lines are inheritance (solid line, hollow triangle).

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Abstract class (`ReportGenerator`)**
   - Holds the template method `generate()`, which calls the steps in a fixed order.
   - It is `final`, so subclasses cannot change the order.
2. **Abstract steps (`fetchData`, `format`)**
   - Steps that every subclass must write.
3. **Common step (`printHeader`)**
   - A step that is the same for everyone, so it lives in the base class.
4. **Hook (`printFooter`)**
   - A step with an empty default. A subclass may override it, but does not have to.
5. **Concrete classes (`SalesReport`, `InventoryReport`)**
   - Fill in the abstract steps, and optionally the hook.
6. **Client (`Main`)**
   - Creates a report and calls `generate()`.

## Example
- [`Example/ReportGenerator.java`](Example/ReportGenerator.java): the abstract class with the template method.
- [`Example/SalesReport.java`](Example/SalesReport.java): fills in the two steps and keeps the default footer.
- [`Example/InventoryReport.java`](Example/InventoryReport.java): fills in the two steps and overrides the footer hook.
- [`Example/Main.java`](Example/Main.java): runs `generate()` on both reports.

Output:
```
=== Report ===
Sales per day: 120,80,200
---
=== Report ===
Stock: Laptop:5, Phone:12
Low stock: Laptop
```

## Types of Template Method
The idea is always "the base class owns the order, and others fill in the steps". There are two common styles in Java. The code in `Example/` uses type 1.

### 1. Inheritance-based (the GoF version)
```java
public abstract class ReportGenerator {
    public final void generate() {             // the template
        String body = format(fetchData());
        System.out.println(body);
        printFooter();                         // hook
    }

    protected abstract String fetchData();     // must override
    protected abstract String format(String data);
    protected void printFooter() { }           // may override
}

public class SalesReport extends ReportGenerator {
    protected String fetchData() { return "120,80,200"; }
    protected String format(String data) { return "Sales per day: " + data; }
}
```
**Explanation**
- The base class has the flow, and subclasses override the steps. This is the style in `Example/`.

**Advantages:** simple, and the compiler forces subclasses to write the abstract steps.

**Disadvantages:** it uses inheritance, so a class can have only one parent, and the choice is fixed when you write the code.

**Use case:** a family of classes that share one flow.

### 2. Functional (steps passed in)
```java
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class Reports {
    public static void generate(Supplier<String> fetchData, UnaryOperator<String> format) {
        String body = format.apply(fetchData.get());   // the order is fixed here
        System.out.println(body);
    }
}
// Reports.generate(() -> "120,80,200", data -> "Sales per day: " + data);
```
**Explanation**
- One method keeps the order, and the steps come in as lambdas. There are no subclasses.

**Advantages:** very short, and no inheritance.

**Disadvantages:** with many steps the parameter list grows, and nothing forces you to pass the right ones.

**Use case:** a short flow with two or three steps.

### Comparison summary
| Type | How are steps supplied? | Uses inheritance? | Best use case |
|---|---|---|---|
| 1. Inheritance-based | Subclass overrides | ✅ Yes | A family of classes with one flow |
| 2. Functional | Lambdas passed in | ❌ No | Short flows with few steps |

## Benefits
- The shared flow is written once, so there is no copied code (DRY).
- The order of the steps is protected, because the template method is `final`.
- A new variant is a small class that fills in only the steps that differ.
- Hooks let subclasses add extra behavior at chosen points.

## Limitations
- Do not use it when the classes share almost nothing. Plain classes are simpler.
- **It uses inheritance.** A subclass is tied to its parent, and it cannot extend another class.
- **Hard to follow.** To understand one subclass, you must read the base class too, and the flow jumps between them.
- **Many steps become heavy.** The more abstract steps the base class has, the harder it is to write a subclass.
- **Easy to break the contract.** A subclass can override a step in a way the base class does not expect. Make steps `protected`, and the template `final`.
- Do not confuse it with Strategy: Template Method changes some steps with inheritance, while Strategy swaps the whole algorithm with composition.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [DRY](../../../Principles/DryKissYagni/DRY/) | `SalesReport` and `InventoryReport` would each copy the whole flow (fetch, format, header, body, footer). A change to the header must be made in every copy. | The flow is written once in `ReportGenerator.generate()`, and the shared `printHeader()` lives there too. |
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | A new report means copying the flow again, and any change to the flow touches every report. | A new `PayrollReport` is one small class that fills in two steps. The base class stays the same. |

## Key notes
- **The key line:** "the base class defines the skeleton, the subclasses fill in the steps" (the Hollywood principle: "don't call us, we'll call you").
- **Look-alikes:** Strategy swaps the entire algorithm at run time using composition. Template Method fixes the skeleton at compile time using inheritance. Factory Method is often one step inside a template method.
- **Real-world examples:** `InputStream.read(byte[])` built on the abstract `read()`, `AbstractList` and `HttpServlet.service()` calling `doGet` and `doPost`, JUnit's `setUp / test / tearDown`, Spring's `JdbcTemplate`.
- **In an interview:** show two classes with the same copied flow, then move the flow into a base class: "the order lives in one place, and each subclass fills in what is different". Good fits in LLD problems: game turns (set up, play, finish), data import and export, report and document pipelines, cooking and beverage recipes.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
