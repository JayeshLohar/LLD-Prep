# Open/Closed Principle (OCP)

## What is it?
The Open/Closed Principle says code should be open for extension, but closed for modification.

In simple words: you should be able to add new behavior without editing code that already works.

## When to apply it
- You see a long conditional (`if` / `else` or `switch`) on a type or a string.
- Every new case means opening the same method and adding another branch.
- Editing the old code makes you afraid of breaking the old cases.

## Real-life example
An online shop gives a discount based on the customer type. `DiscountCalculator` checks the type with a conditional: "REGULAR" gets 5% off and "PREMIUM" gets 10% off.

Then the shop wants a student discount. Someone has to open `DiscountCalculator`, add another branch, and hope the old branches still work. The method grows with every new customer type, and every edit can break something that worked.

After the refactor, each discount is its own class that implements `DiscountPolicy`: `RegularDiscount`, `PremiumDiscount` and the new `StudentDiscount`. `DiscountCalculator` only calls `policy.apply(...)`. The student discount is one new class, and no existing class is edited.

## Violation
File: [`Violation.java`](Violation.java)
- `DiscountCalculator` uses a conditional on the customer type.
- For every new customer type, you must open this method and add another branch.
- The method keeps growing, and every edit can break the old branches.

Output:
```
95.0
90.0
```
It works for the two types it knows. A third type means editing this method again.

## Refactored
File: [`Refactored.java`](Refactored.java)
- Each discount is its own class that implements `DiscountPolicy`.
- `DiscountCalculator` only calls `policy.apply(...)`. It does not care which discount it gets.
- A new `StudentDiscount` is just a new class. No existing class is edited.

Output:
```
95.0
90.0
85.0
```
The third line comes from the new `StudentDiscount`, added without touching the other classes.

## Benefits
- Every edit to working code can introduce a bug. Adding new code is safer than changing old code.
- Old tests keep passing because the old code did not change.
- New cases are small, separate classes that are easy to read and test.

## Limitations
- Do not apply it too early. Wait until you see the second or third case, then refactor.
- It adds an interface and one class for each case, which is more code than one small conditional.
- "Closed" does not mean the code can never change. It means common changes should not need edits to old code. You cannot predict every future change.

## Key notes
- A common sign of an OCP problem: a long conditional (`if` / `else` or `switch`) on a type or a string.
- The usual fix is an interface plus one class for each case (this is the Strategy pattern).
- "Closed" does not mean the code can never change. It means common changes should not need edits to old code.
- Do not apply it too early. Wait until you see the second or third case, then refactor.
