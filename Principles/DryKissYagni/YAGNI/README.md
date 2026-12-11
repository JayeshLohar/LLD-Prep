# YAGNI (You Aren't Gonna Need It)

## What is it?
The YAGNI principle says do not build a feature until you really need it.

In simple words: do not write code for a future that may never come.

## When to apply it
- You catch yourself saying "we might need this later".
- A class, option or interface exists that no current requirement uses.
- You are about to add a general solution for a problem that has only one case today.

## Real-life example
The requirement is "export the data to CSV". A developer also builds `JsonExporter` and `XmlExporter`, an `Exporter` interface and an `ExporterRegistry`, "in case we need them later".

Nobody asked for JSON or XML. But the extra classes still have to be tested, documented and kept working. If JSON is ever needed, the real requirements may be different from the guess.

After the refactor, only `CsvExporter` exists. If JSON is requested later, add it then. It takes a few minutes, and by then you will know what is really needed.

## Violation
File: [`Violation.java`](Violation.java)
- The requirement is "export to CSV".
- The code also adds JSON and XML exporters, an interface and a registry "in case we need them later".
- Nobody uses them, but they must be maintained.

Output:
```
a,b,c
```
Only the CSV path runs. The rest is code nobody uses.

## Refactored
File: [`Refactored.java`](Refactored.java)
- Only `CsvExporter` exists.
- If JSON is requested later, add it then. It will take a few minutes, and by then you will know the real requirements.

Output:
```
a,b,c
```
The same result with a fraction of the code.

## Benefits
- Less code to write, test, read and maintain.
- No wasted work on guesses about the future that turn out wrong.
- Fewer unused features, so fewer places for bugs.

## Limitations
- YAGNI does not mean "never plan". Keep the design clean so that adding a feature later is easy (see OCP), but do not build it now.
- Things that are very hard to change later (public APIs, database schemas) deserve more thought up front.
- A real requirement that is known and coming soon is not "a guess". Use judgment.

## Key notes
- A good check: "Is there a real requirement for this today?" If not, skip it.
- It goes well with KISS: less code, simpler code.
- YAGNI does not mean "never plan". Keep the design clean so that adding a feature later is easy (see OCP), but do not build it now.
- Exception: things that are very hard to change later (public APIs, database schemas) deserve more thought up front.
