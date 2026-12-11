# Interface Segregation Principle (ISP)

## What is it?
The Interface Segregation Principle says no class should be forced to depend on methods it does not use.

In simple words: prefer several small interfaces over one big interface.

## When to apply it
- A class has to write empty methods, or methods that throw `UnsupportedOperationException`, just to satisfy an interface.
- An interface has many unrelated methods.
- A change to one method of an interface forces changes in classes that never use it.

## Real-life example
An office has one interface, `MultiFunctionDevice`, with `print`, `scan` and `fax`. `OfficePrinter` can do all three, so it is fine.

Then the office buys a `BasicPrinter` that can only print. It must still implement `scan` and `fax`, so it throws an error in those two methods. A caller holding a `MultiFunctionDevice` cannot tell from the type that `scan()` will fail. It fails at run time, when the program is already running.

After the refactor, the big interface is split into `Printer`, `Scanner` and `Fax`. `BasicPrinter` implements only `Printer`. `OfficePrinter` implements all three. A method that needs scanning asks for a `Scanner`, so passing a `BasicPrinter` does not even compile.

## Violation
File: [`Violation.java`](Violation.java)
- `MultiFunctionDevice` has `print`, `scan` and `fax` in one interface.
- `BasicPrinter` can only print, but it must still implement `scan` and `fax`, so it throws errors there.
- A caller cannot tell from the type that `scan()` will fail. It fails at runtime.

Output:
```
Printing report.pdf
Surprise: Cannot scan
```
The second line is the run-time surprise.

## Refactored
File: [`Refactored.java`](Refactored.java)
- The big interface is split into `Printer`, `Scanner` and `Fax`.
- `BasicPrinter` implements only `Printer`. `OfficePrinter` implements all three.
- A method that needs scanning asks for a `Scanner`, so passing a `BasicPrinter` is a compile error, not a runtime surprise.

Output:
```
Printing report.pdf
Printing report.pdf
Scanning report.pdf
```
The first line is the basic printer, and the next two are the office printer printing and scanning.

## Benefits
- No empty or error-throwing methods.
- A change to one small interface affects only the classes that use it.
- Small interfaces are easier to understand, implement and mock (replace with a fake) in tests.
- Mistakes are caught when you compile, not when the program runs.

## Limitations
- Do not split too far. Many one-method interfaces that are always used together are hard to find and to name.
- More interfaces means more names to learn.
- It only helps when classes really differ in what they support. If every class does everything, one interface is fine.

## Key notes
- ISP looks at the interface from the side of the caller: each caller should see only what it needs.
- Warning signs: empty methods, methods that throw `UnsupportedOperationException`, interfaces with many unrelated methods.
- ISP is close to SRP, but for interfaces. Both say: keep things focused.
- A class can implement many small interfaces, so splitting does not make implementation harder.
