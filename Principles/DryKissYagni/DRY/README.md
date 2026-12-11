# DRY (Don't Repeat Yourself)

## What is it?
The DRY principle says every piece of knowledge or rule should live in one place only.

In simple words: if you have to change something, you should change it in only one spot.

## When to apply it
- The same rule or formula is copied in two or more places.
- A bug fix has to be made in several places, and it is easy to miss one.
- The same piece of code appears a third time ("rule of three").

## Real-life example
A shop adds 18% tax in three places. `Cart` shows the total, `Invoice` shows the amount due, and `SalesReport` shows the revenue. Each class has its own copy of `price * quantity * 1.18`.

Then the tax changes to 20%. Someone has to find all three copies. If they miss one, the cart, the invoice and the report show different amounts, and nobody notices until a customer complains.

After the refactor, `TaxCalculator` holds the rule and the rate once. `Cart`, `Invoice` and `SalesReport` all call it. Changing `TAX_RATE` once fixes everything.

## Violation
File: [`Violation.java`](Violation.java)
- The rule "price × quantity + 18% tax" is copied in `Cart`, `Invoice` and `SalesReport`.
- If the tax becomes 20%, you must find all three copies. If you miss one, the numbers no longer match.

Output:
```
236.0
236.0
236.0
```
Today all three numbers match. The problem shows when the tax changes and one copy is missed.

## Refactored
File: [`Refactored.java`](Refactored.java)
- `TaxCalculator` holds the rule and the rate once.
- All three classes call it.
- Changing `TAX_RATE` once fixes everything.

Output:
```
236.0
236.0
236.0
```
The output is the same. The difference is that there is now only one place to change.

## Benefits
- Copied code gets out of sync. With one copy, you fix a bug once and it is fixed everywhere.
- Less code means less to read, test and maintain.
- The rule has a name and a home, so it is easy to find.

## Limitations
- Do not merge too early. Wait until you see the same thing a third time ("rule of three").
- Wrong sharing is worse than a little copying. If two things are forced into one function and then need different options, the function becomes messy.
- Two similar-looking pieces of code that change for different reasons are not a DRY problem.

## Key notes
- DRY is about repeated knowledge, not only repeated lines.
- A common rule: wait until you see the same thing a third time ("rule of three").
- Ways to remove repetition: extract a method, a constant, a base class, or a small helper class (prefer helper classes, see Composition over Inheritance).
