# Specification

## What is Specification?
The Specification design pattern is a common design pattern that puts a business rule into its own object. The object answers one question, "does this item satisfy the rule?", and rules can be combined with `and`, `or` and `not`.

Instead of writing one long `if (inStock && price < 600 && category.equals("Electronics"))` in every place that filters products, you write a small rule per condition (`InStockSpecification`, `PriceBelowSpecification`, `CategorySpecification`) and combine them: `electronics.and(inStock).and(cheap)`.

## When to use it
- You have business rules (filters, eligibility checks, validation) that are used in many places.
- Rules must be combined in many different ways, and the combinations change often.
- You want to name, reuse and test each rule on its own.

## Real-life example: filtering products in a shop
An online shop shows products. One page needs "cheap electronics that are in stock". Another needs "out of stock or furniture".

Without the pattern, each page has its own long `if` with the same conditions copied in. A new rule means editing every page, and a rule like "in stock" is easy to write slightly differently in two places.

With the pattern, each condition is a class that implements `Specification<Product>` with one method, `isSatisfiedBy(product)`. The interface has default methods `and`, `or` and `not`, so rules combine like building blocks. The filter loop in `Main` is the same for every rule: it only calls `spec.isSatisfiedBy(product)`.

Later, the shop adds "on sale". You write one `OnSaleSpecification`, and you can mix it with all the old rules at once.

## Structure
![Specification class structure](Diagrams/ClassStructure.png)
- Orange is the specification interface, green are the concrete rules and purple is the item they check. Every concrete rule implements `Specification`, and the rules look at a `Product`.

`and`, `or` and `not` return a new `Specification`, so combined rules are built from other rules.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Specification (`Specification<T>`)**
   - The interface with `isSatisfiedBy(item)`.
   - Its default methods `and`, `or` and `not` build bigger rules from smaller ones.
2. **Concrete specifications (`InStockSpecification`, `PriceBelowSpecification`, `CategorySpecification`)**
   - Each one is one rule. Some hold a value, like a price limit or a category.
3. **Item (`Product`)**
   - The object the rules are checked against.
4. **Client (`Main`)**
   - Builds a rule by combining small ones, and uses it to filter a list.

## Example
- [`Example/Specification.java`](Example/Specification.java): the interface, with `and`, `or` and `not` as default methods.
- [`Example/Product.java`](Example/Product.java): the item that is checked.
- [`Example/InStockSpecification.java`](Example/InStockSpecification.java), [`PriceBelowSpecification.java`](Example/PriceBelowSpecification.java), [`CategorySpecification.java`](Example/CategorySpecification.java): the concrete rules.
- [`Example/Main.java`](Example/Main.java): filters a list of four products with two combined rules.

Output:
```
Cheap electronics in stock:
  Phone
Out of stock or furniture:
  Cable
  Desk
```

## Types of Specification
The idea is always "a rule is an object that says yes or no". There are two common ways to combine rules. The code in `Example/` uses type 1.

### 1. Default methods on the interface
```java
public interface Specification<T> {
    boolean isSatisfiedBy(T item);

    default Specification<T> and(Specification<T> other) {
        return item -> isSatisfiedBy(item) && other.isSatisfiedBy(item);
    }
}
// electronics.and(inStock).and(cheap)
```
**Explanation**
- The combine methods live in the interface and return lambdas. This is the style in `Example/`.

**Advantages:** very little code, and the rules read like a sentence.

**Disadvantages:** a lambda has no name and no `toString()`, so it is harder to log or print which rule failed.

**Use case:** most in-memory filtering.

### 2. Composite classes (`AndSpecification`, `OrSpecification`, `NotSpecification`)
```java
public class AndSpecification<T> implements Specification<T> {
    private final Specification<T> left;
    private final Specification<T> right;

    public AndSpecification(Specification<T> left, Specification<T> right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean isSatisfiedBy(T item) {
        return left.isSatisfiedBy(item) && right.isSatisfiedBy(item);
    }
}
```
**Explanation**
- Each combination is a named class that holds its two rules (this is the Composite pattern).

**Advantages:** the combined rule has a clear type, can be inspected, printed or translated (for example into a database query).

**Disadvantages:** more classes and more code.

**Use case:** when you need to look inside a rule, for example to build a SQL `WHERE` clause from it.

### Comparison summary
| Type | How are rules combined? | Can you inspect the rule? | Best use case |
|---|---|---|---|
| 1. Default methods | Lambdas in the interface | ❌ Not easily | Simple in-memory filtering |
| 2. Composite classes | Named classes | ✅ Yes | Printing, logging or translating rules |

## Benefits
- Each rule is written once and reused (DRY).
- A new rule is a new class, and old code does not change (Open/Closed Principle).
- Each rule is small and easy to unit test.
- Rules are combined at run time, so users can even build them from a search form.

## Limitations
- Do not use it for one or two simple conditions that are used in one place. A plain `if` is clearer.
- **More classes.** Every rule is a class, which is a lot for a small program.
- **Slow on big data.** Checking each item in memory with `isSatisfiedBy` is slow for millions of rows. The database should filter instead, and that needs rules that can become a query (type 2).
- **Hard to debug combined rules.** With lambdas, you cannot easily see which part of a combined rule said no.
- Do not confuse it with Strategy: Strategy swaps how a job is done, while a Specification answers yes or no and can be combined.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | A new rule means editing the `if` in every page that filters products. | You write one new class, such as `OnSaleSpecification`, and combine it with the old rules. |
| [DRY](../../../Principles/DryKissYagni/DRY/) | A rule like "in stock" is copied into several pages, and the copies can drift apart. | `InStockSpecification` is written once and reused everywhere. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | Each page mixes its own work with the rule logic. | Each specification class holds exactly one rule. |

## Key notes
- **The key line:** "a business rule is an object, and rules combine with and, or and not".
- **Look-alikes:** Composite is how `and`, `or` and `not` are built (type 2). Strategy swaps an algorithm, while Specification only returns a boolean. Chain Of Responsibility passes a request along handlers, while Specification combines checks into one answer. Java's `Predicate<T>` is a ready-made specification.
- **Real-world examples:** `java.util.function.Predicate` with `and`, `or` and `negate`, Spring Data JPA `Specification`, JPA Criteria API, search filters on shopping sites.
- **In an interview:** show the same long `if` copied in two places, then turn each condition into a rule and combine them: "rules are objects, so I can name, reuse and combine them". Good fits in LLD problems: coupon and discount eligibility, search and filter, validation rules, matching rules.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
