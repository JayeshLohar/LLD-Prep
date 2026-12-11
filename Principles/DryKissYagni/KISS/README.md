# KISS (Keep It Simple, Stupid)

## What is it?
The KISS principle says to choose the simplest solution that solves the problem.

In simple words: if two designs work, pick the one that is easier to understand.

## When to apply it
- You have to read every line twice to be sure a simple piece of code is right.
- The code has extra variables, flags or layers that do not change the result.
- A pattern, interface or factory was added where a plain method would do.

## Real-life example
A team needs a method that checks whether a word reads the same forwards and backwards (a palindrome, like "level"). One version copies the text into a char array, uses two pointers, keeps a flag, writes a useless `result && true`, and ends with `if (result == true) return true; else return false;`.

It works, but a new team member has to read every line to be sure. A bug could hide in any of them. The simple version is one line: reverse the text and compare it with the original. You can see at a glance that it is correct.

## Violation
File: [`Violation.java`](Violation.java)
- The palindrome check uses a char array, two pointers, a flag, a useless `result && true` and an `if (x == true) return true else return false`.
- It works, but you have to read every line to be sure.

Output:
```
true
false
```
The answer is right. The code is just harder than it needs to be.

## Refactored
File: [`Refactored.java`](Refactored.java)
- One line: reverse the text and compare it with the original.
- You can see at a glance that it is correct.

Output:
```
true
false
```
The same answers, with much less code to read.

## Benefits
- Code is read much more often than it is written, and simple code is quick to read.
- Simple code has fewer places for bugs to hide.
- A new team member can understand and change it quickly.

## Limitations
- Simple is not the same as short. Choose the version that is easiest to read, not the cleverest one.
- Sometimes real complexity is needed. If a performance need is real, measure first, then make the code more complex only where it matters.
- Do not oversimplify and ignore a real requirement.

## Key notes
- Simple is not the same as short. Choose the version that is easiest to read, not the cleverest one.
- Avoid extra layers (interfaces, factories, patterns) when a plain method is enough.
- Design patterns are tools. Using one where it is not needed breaks KISS.
- If a performance need is real, measure first, then make the code more complex only where it matters.
