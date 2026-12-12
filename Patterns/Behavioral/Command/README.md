# Command

## What is Command?
The Command design pattern is a behavioral design pattern that turns a request into an object. The object holds everything needed to run the request (what to do and who does it), so you can store it, pass it around, run it later or undo it.

Instead of `RemoteControl` calling `light.turnOn()` directly, you wrap the call in a `LightOnCommand` and give it to the remote with `remote.press(command)`.

## When to use it
- You want to undo and redo actions.
- You want to queue requests, schedule them or log them.
- You want the object that triggers a request (a button, a menu) to be separate from the object that does the work.

## Real-life example: a remote control for a light
Imagine a remote with buttons. The first idea is for the remote to call `light.turnOn()` and `light.turnOff()` itself. Then the remote knows about `Light`. If the shop adds a fan, a TV and a door, the remote needs a new branch for every device. Undo is also hard, because the remote does not remember what it did.

With the pattern, each action is a small object: `LightOnCommand` and `LightOffCommand`. Both implement `Command`, which has `execute()` and `undo()`. Each one holds the `Light` (the receiver) and knows how to do its job and how to reverse it.

`RemoteControl` (the invoker) only knows the `Command` interface. When you call `press(command)`, it runs `command.execute()` and keeps the command in a history. Calling `undo()` takes the last command and runs its `undo()`.

Later, the shop adds a fan. You write `FanOnCommand` and `FanOffCommand`. `RemoteControl` and the light commands stay the same.

## Structure
![Command class structure](Diagrams/ClassStructure.png)
- Orange is the command interface, green are the concrete commands, blue is the invoker and purple is the receiver. `RemoteControl` holds `Command` objects, and each concrete command holds the `Light` it works on.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Command (`Command`)**
   - The interface for every request.
   - It has `execute()` and `undo()`.
2. **Concrete commands (`LightOnCommand`, `LightOffCommand`)**
   - Each one holds a receiver and calls it inside `execute()`.
   - `undo()` does the opposite action.
3. **Receiver (`Light`)**
   - The object that really does the work (`turnOn`, `turnOff`).
   - It knows nothing about commands.
4. **Invoker (`RemoteControl`)**
   - Runs commands and keeps a history for undo.
   - It does not know what a command does or who the receiver is.
5. **Client (`Main`)**
   - Creates the receiver and the commands, and gives them to the invoker.

## Example
- [`Example/Command.java`](Example/Command.java): the command interface.
- [`Example/Light.java`](Example/Light.java): the receiver.
- [`Example/LightOnCommand.java`](Example/LightOnCommand.java), [`LightOffCommand.java`](Example/LightOffCommand.java): the concrete commands.
- [`Example/RemoteControl.java`](Example/RemoteControl.java): the invoker, with undo.
- [`Example/Main.java`](Example/Main.java): presses two commands, then undoes three times (the last one has nothing left to undo).

Output:
```
Light is ON
Light is OFF
--- undo ---
Light is ON
Light is OFF
Nothing to undo
```

## Types of Command
The idea is always "a request is an object". There are two common styles in Java. The code in `Example/` uses type 1.

### 1. Class-based Command (the GoF version)
```java
public interface Command {
    void execute();
    void undo();
}

public class LightOnCommand implements Command {
    private final Light light;

    public LightOnCommand(Light light) { this.light = light; }

    @Override
    public void execute() { light.turnOn(); }

    @Override
    public void undo() { light.turnOff(); }
}
// remote.press(new LightOnCommand(light));
```
**Explanation**
- Each command is a named class that holds its receiver. This is the style in `Example/`.

**Advantages:** a command can hold data (a receiver, old values for undo) and is easy to test, log and save.

**Disadvantages:** one small class per action.

**Use case:** commands that need undo, or that carry data.

### 2. Functional (lambda) Command
```java
// Command has one method here, so a lambda or method reference is enough.
Runnable turnOn = light::turnOn;
Runnable turnOff = light::turnOff;

remote.press(turnOn);
```
**Explanation**
- If you only need `execute()`, a `Runnable` (or your own one-method interface) replaces the class.

**Advantages:** very short, no extra classes.

**Disadvantages:** a lambda has no name and no `undo()`, so it is hard to undo, log or save.

**Use case:** simple task queues and callbacks, like `executor.submit(...)`.

### Comparison summary
| Type | Supports undo? | Can hold its own data easily? | Best use case |
|---|---|---|---|
| 1. Class-based | ✅ Yes | ✅ Yes | Undo/redo, logs, commands with data |
| 2. Functional | ❌ Not easily | ❌ Not easily | Simple queues and callbacks |

## Benefits
- The sender and the receiver are separate: `RemoteControl` never knows about `Light` (loose coupling).
- You add a new command without changing the invoker (Open/Closed Principle).
- Undo and redo are easy: keep a history of commands.
- You can queue, schedule, log or replay commands.

## Limitations
- Do not use it for a simple direct call. A method call is clearer.
- **More classes.** Every action becomes a class, so a big system gets many small ones.
- **Undo needs care.** A command must remember what it changed. Undoing "delete" means saving the deleted data first.
- **Stale receivers.** A saved command still points to its receiver. If the state changed in between, `undo()` may do the wrong thing.
- Do not confuse it with Strategy: a Command is a request to do something once (it can be undone), while a Strategy is a way to do a job that you swap.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | `RemoteControl` would know how every device works (turn the light on, start the fan) and also how to undo each action. | `RemoteControl` only runs commands and keeps a history. `Light` only does the work. Each command knows its own `execute()` and `undo()`. |
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | Each new device or action (a fan) adds a new branch inside `RemoteControl`. | Write `FanOnCommand` and `FanOffCommand`. `RemoteControl` does not change. |
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | `RemoteControl` depends on the concrete `Light` and its methods. | `RemoteControl` depends only on the `Command` interface. |

## Key notes
- **The key line:** "wrap a request in an object, so you can pass it, store it and undo it".
- **Look-alikes:** Strategy swaps how a job is done, while Command is one request with a receiver. Memento saves state for undo, while Command saves the action. Both are often used together in editors.
- **Real-world examples:** `Runnable` and `Callable` given to an `ExecutorService`, undo/redo in text editors, button actions in GUIs, job queues, database transactions that are replayed from a log.
- **In an interview:** show the remote calling the light directly, then ask "how do I undo it?" and wrap each action in a command with `execute()` and `undo()`. Good fits in LLD problems: undo/redo, task queues and schedulers, ATM and wallet transactions, game moves.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
