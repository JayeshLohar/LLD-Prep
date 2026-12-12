# Abstract Factory

## What is Abstract Factory?
The Abstract Factory design pattern is a creational design pattern that creates a whole family of related objects through one factory, without naming their concrete classes. You pick one factory, and everything it makes fits together.

In Factory Method you ask for one object. Here you ask for a set of objects that are guaranteed to be compatible.

Instead of writing `new LightButton()` and `new LightCheckbox()` one by one, you ask a `UiFactory` for `createButton()` and `createCheckbox()`. Whichever factory you hold, the objects it gives you match.

## When to use it
- You need to create a group of related objects (a `Button` and a `Checkbox` of the same theme) without hardcoding the actual classes.
- Objects from one family must always be used together (never a dark button with a light checkbox).
- You want to switch the whole family (light to dark) from one place.

## Real-life example: light and dark theme
Imagine a settings screen with a Save button and a "Notify me" checkbox. The app has two themes: light and dark.

A `DarkButton` with a `LightCheckbox` would look wrong. So the screen (`SettingsScreen`) does not create the parts itself. It is given a `UiFactory`. If it gets a `LightUiFactory`, it gets a light button and a light checkbox. If it gets a `DarkUiFactory`, it gets a dark pair. It can never get a mixed pair.

Later, the company adds a "high contrast" theme. You write `HighContrastButton`, `HighContrastCheckbox` and `HighContrastUiFactory`. `SettingsScreen` does not change at all.

## Structure
![Abstract Factory class structure](Diagrams/ClassStructure.png)
- Blue boxes are factories, green boxes are products. Each concrete factory makes one full family, and the client only talks to `UiFactory`, `Button` and `Checkbox`.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Abstract factory (`UiFactory`)**
   - Lists one create method for each kind of product: `createButton()` and `createCheckbox()`.
2. **Concrete factories (`LightUiFactory`, `DarkUiFactory`)**
   - Each one creates the products of one family.
3. **Abstract products (`Button`, `Checkbox`)**
   - The interfaces of each kind of product. Both have `render()`.
4. **Concrete products (`LightButton`, `LightCheckbox`, `DarkButton`, `DarkCheckbox`)**
   - The real classes, one for each family and kind.
5. **Client (`SettingsScreen`)**
   - Receives a factory and uses only the abstract types. It never names a Light or Dark class.

## Example
- [`Example/Button.java`](Example/Button.java), [`Checkbox.java`](Example/Checkbox.java): the abstract products.
- [`Example/LightButton.java`](Example/LightButton.java), [`LightCheckbox.java`](Example/LightCheckbox.java): the light family.
- [`Example/DarkButton.java`](Example/DarkButton.java), [`DarkCheckbox.java`](Example/DarkCheckbox.java): the dark family.
- [`Example/UiFactory.java`](Example/UiFactory.java): the abstract factory.
- [`Example/LightUiFactory.java`](Example/LightUiFactory.java), [`DarkUiFactory.java`](Example/DarkUiFactory.java): the concrete factories.
- [`Example/SettingsScreen.java`](Example/SettingsScreen.java): the client that only uses the interfaces.
- [`Example/Main.java`](Example/Main.java): runs the example.

Output:
```
-- Light theme --
Light button: white background, dark text
Light checkbox: dark tick on white box
-- Dark theme --
Dark button: black background, light text
Dark checkbox: light tick on black box
```

## Variations
The classic pattern is in `Example/` (one factory class for each family). These are the other common ways to build or pick the factory.

### 1. Classic: one factory class for each family
```java
public interface UiFactory {
    Button createButton();
    Checkbox createCheckbox();
}

public class DarkUiFactory implements UiFactory {
    public Button createButton()     { return new DarkButton(); }
    public Checkbox createCheckbox() { return new DarkCheckbox(); }
}
```
**Explanation**
- `LightUiFactory` and `DarkUiFactory` implement `UiFactory`. This is the GoF version, and it is shown in the Example section.

**Advantages:** one class owns the whole family, so a mixed pair cannot happen.

**Disadvantages:** one extra class for every family.

**Use case:** the default choice.

### 2. Picking the factory from config (a "factory of factories")
```java
public class UiFactories {
    public static UiFactory forTheme(String theme) {
        switch (theme) {
            case "light": return new LightUiFactory();
            case "dark":  return new DarkUiFactory();
            default: throw new IllegalArgumentException("Unknown theme: " + theme);
        }
    }
}
// UiFactory factory = UiFactories.forTheme(config.get("theme"));
// new SettingsScreen(factory).show();
```
**Explanation**
- The client should receive the factory once. A small class chooses the right one from a setting, so the choice is made in one place.

**Advantages:** the rest of the code never names a concrete factory.

**Disadvantages:** this `switch` must change for each new family. Keep it in one spot, or load it from a registry (see Factory Method, type 5).

**Use case:** the theme, vendor or region comes from a setting.

### 3. Factory built from suppliers (no factory classes)
```java
import java.util.function.Supplier;

public class UiKit {
    private final Supplier<Button> buttonMaker;
    private final Supplier<Checkbox> checkboxMaker;

    public UiKit(Supplier<Button> buttonMaker, Supplier<Checkbox> checkboxMaker) {
        this.buttonMaker = buttonMaker;
        this.checkboxMaker = checkboxMaker;
    }

    public Button createButton()     { return buttonMaker.get(); }
    public Checkbox createCheckbox() { return checkboxMaker.get(); }
}
// UiKit dark = new UiKit(DarkButton::new, DarkCheckbox::new);
```
**Explanation**
- If a family is only a list of "how to make each product", you can skip the concrete factory classes and pass the makers in.

**Advantages:** fewer classes. A new family is one line.

**Disadvantages:** nothing forces you to pass products that belong together. A mistake like `new UiKit(DarkButton::new, LightCheckbox::new)` compiles. The classic version prevents this, because one class owns the whole family.

**Use case:** small, simple families, or quick tests.

### 4. Factory Methods vs Prototypes inside the factory
**Explanation**
- The classic version implements each `create...()` as a Factory Method (it calls `new`).
- Another way is for the factory to keep one ready object of each product and return a copy (see Prototype).

**Advantages:** useful when the objects are costly to set up.

**Disadvantages:** every product must know how to copy itself.

**Use case:** products that are slow to build, such as ones that load data.

### Comparison summary

| Type | Mixed family possible? | Extra classes per family | Best use case |
|---|---|---|---|
| 1. Classic | ✅ No (safe) | ⚠️ A factory and its products | The default choice |
| 2. Picked from config | ✅ No (safe) | ⚠️ Same as classic | The family comes from a setting |
| 3. Suppliers | ❌ Yes (you can mix by mistake) | ✅ None | Small, simple families |
| 4. Prototype-based | ✅ No (safe) | ⚠️ Same as classic | Costly products |

## Benefits
- It groups related objects into families.
- It makes sure products are compatible (no `DarkButton` with `LightCheckbox`).
- It is easy to switch the whole family. Just change the factory.
- The client uses only interfaces, so it is not tied to any concrete class.

## Limitations
- Adding a new product kind (for example `Slider`) is costly. You must change the abstract factory and every concrete factory.
- It creates many classes: families times product kinds.
- Do not use it when you only create one kind of object. Factory Method is enough.
- Do not use it when the family will never change. Plain construction is simpler (YAGNI).
- The client must receive the factory once (constructor or config). If it creates the factory with `new LightUiFactory()` itself, you lose the benefit.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | `SettingsScreen` would pick the classes with `if (theme == "dark") new DarkButton() else new LightButton()`, and the same check would be repeated wherever a button or checkbox is made. A "high contrast" theme means editing every one of those places. | You write `HighContrastButton`, `HighContrastCheckbox` and `HighContrastUiFactory`. `SettingsScreen` and the old classes are not edited. |
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | `SettingsScreen` (the high-level code) names concrete classes such as `DarkButton` and `LightCheckbox`, so it depends on them. | `SettingsScreen` only knows `UiFactory`, `Button` and `Checkbox`. The concrete classes depend on those interfaces too. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | The screen code both draws the screen and decides which family of classes to build. | Choosing the family is the job of the factory. `SettingsScreen` only uses what it is given. |

## Key notes
- **Factory Method vs Abstract Factory:** Factory Method makes one product with inheritance. Abstract Factory makes a family of products with an object. Abstract Factory is a group of factory methods, usually used with composition (the client holds a factory).
- **Real-world examples:** `javax.xml.parsers.DocumentBuilderFactory` and `TransformerFactory`, UI toolkits that make widgets for Windows, macOS or Linux, database layers that give a matching `Connection`, `Command` and `Reader` for each vendor, and cross-cloud code that makes a matching storage client and queue client for each provider.
- **In an interview:** say aloud: "products from one factory are guaranteed to be compatible". Name the downside before the interviewer does: adding a new product kind touches every factory.
- It is often combined with Singleton (one factory per app) and Factory Method (each create method is one).
- A good fit in an LLD round is a case like "support several payment regions" or "support several cloud providers".

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
