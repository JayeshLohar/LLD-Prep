# Bridge

## What is Bridge?
The Bridge design pattern is a structural design pattern that splits a class that changes in two directions into two separate parts, and connects them with a link (the bridge). One part is "what it does" (the abstraction, here the remote) and the other is "how it does it" (the implementation, here the device).

Instead of one class for each pair, like `AdvancedTvRemote` and `BasicRadioRemote`, you write a remote class and a device class, and give each remote a `Device`.

## When to use it
- A class varies in two independent ways (remotes `RemoteControl` and `AdvancedRemote`, with devices `Tv` and `Radio`).
- You want to avoid one class for every pair, so the classes add up (2 + 2) and do not multiply (2 x 2).
- You want to change or swap either side without touching the other.

## Real-life example: remotes and devices
Imagine a shop that sells remote controls. There are two kinds of remote: a basic one (`RemoteControl`) that turns the power on and off and changes the volume, and an advanced one (`AdvancedRemote`) that also has a mute button. There are also two kinds of device: a `Tv` and a `Radio`.

If you used inheritance only, you would need a class for every pair: `BasicTvRemote`, `BasicRadioRemote`, `AdvancedTvRemote`, `AdvancedRadioRemote`. That is 2 x 2 = 4 classes. Add a `Speaker` and you must add a new class for every remote.

With a bridge, the two sides are separate:
- The remote side (`RemoteControl`, `AdvancedRemote`) holds a `Device`. This link is the bridge.
- The device side (`Device`, `Tv`, `Radio`) knows how to turn on and off and how to set the volume.

The remote only calls `Device` methods, so it works with any device. In the example, a basic remote works with a TV, and an advanced remote works with a radio.

Later, the shop adds a `Speaker`. You write one new class, `Speaker`, and every remote works with it. Or it adds a `VoiceRemote`. You write one new class, and it works with every device. The other side does not change.

## Structure
![Bridge class structure](Diagrams/ClassStructure.png)
- Blue is the abstraction side and green is the implementation side. `RemoteControl` holds a `Device` (the bridge) and sends the work to it. Remotes and devices can each get new classes without touching the other side.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Abstraction (`RemoteControl`)**
   - What the client uses.
   - It holds a reference to the implementation (a `Device`).
2. **Refined abstraction (`AdvancedRemote`)**
   - Extends the abstraction with more features, like `mute()`.
3. **Implementation (`Device`)**
   - The interface for the low-level work.
   - It does not have to match the abstraction's methods.
4. **Concrete implementations (`Tv`, `Radio`)**
   - The real classes behind the interface.
5. **Client (`Main`)**
   - Picks one of each and joins them.

## Example
- [`Example/Device.java`](Example/Device.java): the implementation interface.
- [`Example/Tv.java`](Example/Tv.java), [`Radio.java`](Example/Radio.java): the concrete devices.
- [`Example/RemoteControl.java`](Example/RemoteControl.java): the abstraction, which holds a `Device`.
- [`Example/AdvancedRemote.java`](Example/AdvancedRemote.java): a refined abstraction that adds `mute()`.
- [`Example/Main.java`](Example/Main.java): joins a basic remote with a TV and an advanced remote with a radio.

Output:
```
TV is on
TV volume: 40
Radio is on
Radio volume: 20
Radio volume: 0
```
The basic remote turned the TV on and raised its volume from 30 to 40. The advanced remote turned the radio on, raised its volume from 10 to 20, and then muted it.

## Benefits
- Avoids the class explosion: two directions of change add up (2 + 2) and do not multiply (2 x 2).
- Each side can change and grow on its own.
- You can switch the implementation at run time (give a remote another device).
- It hides the implementation details from the client code.
- It follows the Open/Closed Principle and Composition over Inheritance.

## Limitations
- Do not use it when there is only one direction of change. Plain inheritance or a Strategy is enough.
- Do not use it when the class is small and stable. The extra interface and class add cost with no benefit.
- Do not use it if you are not sure the second direction will ever appear (YAGNI).
- It is hard to see in code, because it looks like plain composition. Name the two sides clearly so the idea is visible.
- Choose the split carefully. If the abstraction and the implementation are cut in the wrong place, the bridge gets in the way.
- The implementation interface should be small and about basic operations. Do not copy the abstraction's methods into it.
- Do not use it when the two sides must know a lot about each other. Then they are not truly separate.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Composition over Inheritance](../../../Principles/CompositionOverInheritance/) | Inheritance only gives one class per pair (`BasicTvRemote`, `BasicRadioRemote`, `AdvancedTvRemote`, `AdvancedRadioRemote`). The classes multiply (2 x 2). | A remote holds a `Device`. The classes add up (2 + 2), and any remote works with any device. |
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | Adding a `Speaker` means writing a new class for every kind of remote, and adding a remote type means a new class for every device. | Adding `Speaker` is one new class, and every remote already works with it. |
| [DRY](../../../Principles/DryKissYagni/DRY/) | The TV code (power, volume) would be copied into each remote-and-TV class, and the radio code into each remote-and-radio class. | `Tv` and `Radio` hold that code once, and the remotes reuse it through `Device`. |

## Key notes
- **Real-world examples:** JDBC (your code uses `Connection` and `Statement`, and each database driver supplies the implementation). Java's `java.util.logging` and SLF4J (a logging API on one side, different logging backends on the other). GUI libraries (a `Window` abstraction with different operating-system implementations behind it). Graphics code (shapes like circle and square, drawn by different renderers like vector and raster).
- **Bridge vs Adapter:** Adapter is used after the fact, to make two existing interfaces fit. Bridge is planned up front, so that two parts can change separately.
- **Bridge vs Strategy:** both use composition. Strategy swaps one algorithm. Bridge joins two whole hierarchies, each with its own subclasses.
- **In an interview:** start with the class-explosion picture: "two directions of change, so the classes would multiply". Then show how the bridge makes it add.
- **Good fits in an LLD round:** notifications (message type x channel), shapes (shape x renderer), payments (payment type x gateway).

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
