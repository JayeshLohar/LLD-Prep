# Interpreter

## What is Interpreter?
The Interpreter design pattern is a behavioral design pattern that defines a small language as a set of classes, one class per rule, and evaluates a sentence of that language by walking a tree of those objects.

Instead of one big method that parses and calculates `x + 10 - y` with string tricks, you build the sentence as objects (`SubtractExpression(AddExpression(x, 10), y)`) and call `interpret(context)` on the top one.

## When to use it
- You have a small, simple language or rule format that you need to evaluate many times (math, filters, search queries, rules).
- The rules are easy to describe as a grammar, and each rule can be one class.
- You want to add a new rule by adding a class.

## Real-life example: a tiny calculator
Imagine a calculator that understands numbers, variables, `+` and `-`. The user types `x + 10 - y`, and gives values for `x` and `y`.

Without the pattern, you write one long method that splits the text, checks each piece and calculates by hand. Each new operator (`*`, `/`) means more branches in the same method.

With the pattern, each rule of the language is a class that implements `Expression`:
- `NumberExpression` and `VariableExpression` are the simple pieces (terminals). They have nothing inside.
- `AddExpression` and `SubtractExpression` are built from two other expressions (non-terminals).

The sentence `x + 10 - y` becomes a tree of these objects. Each node calls `interpret(context)` on its children and combines the results. The `Context` holds the variable values, so the same tree gives a new answer when the values change: 12 for `x=5, y=3` and 22 for `x=20, y=8`.

Later, the calculator needs multiplication. You write one `MultiplyExpression` class. The old classes stay the same.

## Structure
![Interpreter class structure](Diagrams/ClassStructure.png)
- Orange is the expression interface, blue are the terminal expressions, green are the non-terminal expressions and purple is the context. The green classes each hold two `Expression` objects (`left` and `right`), which is how the tree is built.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Abstract expression (`Expression`)**
   - The interface for every rule. It has one method: `interpret(context)`.
2. **Terminal expressions (`NumberExpression`, `VariableExpression`)**
   - The smallest pieces. They return a value and do not hold other expressions.
3. **Non-terminal expressions (`AddExpression`, `SubtractExpression`)**
   - Each one holds other expressions and combines their results.
4. **Context (`Context`)**
   - Holds the information the expressions need while they run, here the values of the variables.
5. **Client (`Main`)**
   - Builds the tree (or gets it from a parser), fills the context and calls `interpret(...)`.

## Example
- [`Example/Expression.java`](Example/Expression.java): the abstract expression.
- [`Example/Context.java`](Example/Context.java): the variable values.
- [`Example/NumberExpression.java`](Example/NumberExpression.java), [`VariableExpression.java`](Example/VariableExpression.java): the terminals.
- [`Example/AddExpression.java`](Example/AddExpression.java), [`SubtractExpression.java`](Example/SubtractExpression.java): the non-terminals.
- [`Example/Main.java`](Example/Main.java): builds the tree for `x + 10 - y` by hand and evaluates it with two sets of values.

Output:
```
x + 10 - y with x=5, y=3  ->  12
x + 10 - y with x=20, y=8 ->  22
```

The example builds the tree in code. A real program would use a parser to turn the text into this tree. The pattern does not cover parsing.

## Types of Interpreter
The idea is always "one class per rule, and a tree that evaluates itself". There are two common styles in Java. The code in `Example/` uses type 1.

### 1. Class-based Interpreter (the GoF version)
```java
public interface Expression {
    int interpret(Context context);
}

public class AddExpression implements Expression {
    private final Expression left;
    private final Expression right;

    public AddExpression(Expression left, Expression right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public int interpret(Context context) {
        return left.interpret(context) + right.interpret(context);
    }
}
```
**Explanation**
- Every rule is a named class. This is the style in `Example/`.

**Advantages:** each rule is easy to read, test and extend.

**Disadvantages:** one class per rule, so a big grammar means a lot of classes.

**Use case:** a small grammar with a few rules.

### 2. Functional (lambda) Interpreter
```java
import java.util.function.ToIntFunction;

ToIntFunction<Context> x = ctx -> ctx.get("x");
ToIntFunction<Context> ten = ctx -> 10;
ToIntFunction<Context> sum = ctx -> x.applyAsInt(ctx) + ten.applyAsInt(ctx);
// sum.applyAsInt(context)
```
**Explanation**
- Each rule is a function from the context to a value, and bigger rules are built by combining functions.

**Advantages:** very short, and no extra classes.

**Disadvantages:** the tree is hidden inside lambdas, so you cannot print it or inspect it.

**Use case:** quick rules built in code.

### Comparison summary
| Type | Each rule is | Can you inspect or print the tree? | Best use case |
|---|---|---|---|
| 1. Class-based | A class | ✅ Yes | Small grammars you want to read and extend |
| 2. Functional | A lambda | ❌ Not easily | Quick, built-in-code rules |

## Benefits
- Each rule is its own class, so the grammar is easy to read and to change (Single Responsibility Principle).
- You add a new rule without changing the old ones (Open/Closed Principle).
- The same tree can be evaluated many times with different contexts.
- A sentence is just a tree of objects, so it can be built in code, stored and reused.

## Limitations
- Do not use it for a large or complex grammar. It becomes many classes that are hard to maintain, and a parser generator is a better tool.
- **It does not parse.** You must build the tree yourself or write a parser.
- **Slow for big inputs.** Walking a tree of objects costs more than compiled code.
- **Rules that change the grammar** mean new classes, and a shared change touches many of them.
- Use it only when the language is small and stable.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | One long method with a branch for each operator. A new operator (`*`) means editing that method. | A new rule is a new class, for example `MultiplyExpression`. The old classes stay the same. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | One method splits the text, checks each piece and calculates, all in one place. | Each rule is one small class with one job: `NumberExpression`, `AddExpression` and so on. |

## Key notes
- **The key line:** "a sentence is a tree of objects, and each object knows how to evaluate itself".
- **Look-alikes:** The tree is a Composite: terminals are the leaves and non-terminals are the branches. Visitor can add operations (print, check) to the tree without changing its classes. Interpreter gives the tree its meaning, but not a way to walk it from outside.
- **Real-world examples:** regular expressions (`java.util.regex.Pattern`), SQL and expression parsers, Spring's SpEL, rule engines, search-filter syntax.
- **In an interview:** say it fits a small grammar: build the tree, call `interpret`. Mention that for anything big you would use a parser library. Good fits in LLD problems: rule and discount engines, search filters, simple calculators, permission rules.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
