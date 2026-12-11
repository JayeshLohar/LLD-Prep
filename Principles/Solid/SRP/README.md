# Single Responsibility Principle (SRP)

## What is it?
The Single Responsibility Principle says a class should have only one reason to change.

In simple words: one class, one job.

## When to apply it
- A class has many unrelated methods, for example data, rules, saving and printing together.
- You need the word "and" to describe the class ("it calculates pay **and** saves data").
- A change in one area (the pay rules) keeps forcing edits in a class that is also about something else (the database).

## Real-life example
A company has one `Employee` class. It holds the name and hours worked, works out the pay, saves the employee to the database and prints the pay report.

Now three different groups ask for changes. HR changes the overtime rule. The database team moves to a new database. Finance wants a new report layout. All three must open the same `Employee` class, and a change for one group can break the work of the others. To test just the pay rules, you also have to carry the save and report code.

After the refactor, `Employee` only holds data. `PayCalculator` knows the pay rules, `EmployeeRepository` knows how to save, and `PayReportPrinter` knows how to format the report. When HR changes the overtime rule, only `PayCalculator` changes.

## Violation
File: [`Violation.java`](Violation.java)
- `Employee` does three jobs: it holds data, calculates pay, and saves to the database.
- It has three reasons to change: the pay rules, the database, or the report layout.
- To test the pay rules, you also drag in the save and report code.

Output:
```
INSERT INTO employee VALUES ('Asha')
Asha earned 950.0
```
The output is correct. The problem is not what it prints. The problem is that one class has three reasons to change.

## Refactored
File: [`Refactored.java`](Refactored.java)
- `Employee` only holds data.
- `PayCalculator` knows the pay rules.
- `EmployeeRepository` knows how to save.
- `PayReportPrinter` knows how to format the report.
- Now a change to the overtime rule touches only `PayCalculator`.

Output:
```
INSERT INTO employee VALUES ('Asha')
Asha earned 950.0
```
The output is the same. Only the structure is better.

## Benefits
- A change to one job cannot break the others.
- Small classes with one job are easier to read, test and reuse.
- Different people can change different classes without getting in each other's way.

## Limitations
- Do not go too far. Many tiny classes with no clear purpose are also a problem.
- Splitting a small class that never changes adds files and wiring (passing objects around) for no gain.
- "One job" is not "one method". Group things that change for the same reason.

## Key notes
- "One job" does not mean "one method". It means one reason to change, one group of people who ask for changes.
- A quick check: if you need the word "and" to describe the class ("it calculates pay and saves data"), it probably does too much.
- SRP is the base for the other principles. Smaller classes are easier to extend (OCP) and to swap (DIP).
