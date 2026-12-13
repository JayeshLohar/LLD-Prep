# How to Read the UML Arrows

Every pattern has a class diagram in its `UmlArrowsDiagrams/` folder. This page explains the lines and arrows used in them.

## The quick table

| Relationship | Line | Arrow end | Meaning | Example |
|---|---|---|---|---|
| Inheritance ("is a") | Solid | Hollow triangle | A class extends another class | `EmailService` is a `NotificationService` |
| Implementation ("is a") | **Dashed** | Hollow triangle | A class implements an interface | `EmailNotification` implements `Notification` |
| Association ("has a") | **Solid** | Plain arrow | A class keeps the other as a field | `RemoteControl` has a `Device` |
| Aggregation ("has a", weak) | Solid | Hollow diamond | A whole holds parts that can live on their own | A team has players |
| Composition ("has a", strong) | Solid | Filled diamond | A whole owns parts that die with it | A `Folder` owns its items |
| Dependency ("uses") | **Dashed** | Open arrow | A class needs the other only for a moment, inside a method | `EmailService` creates an `EmailNotification` |

## Two ways to remember it

1. **Solid or dashed?** If a class stores the other in a field, the line is solid. If it only uses the other inside a method, the line is dashed. The one exception is "implements", which UML always draws dashed, with a hollow triangle.
2. **Which way does the arrow point?** It always points **to the thing being used, extended or implemented**. `EmailService` points to `NotificationService`, not the other way round.

## Each one in code

**Inheritance:** solid line, hollow triangle

![Inheritance](UmlArrowsDiagrams/Inheritance.png)
```java
public class EmailService extends NotificationService { }
```

**Implementation:** dashed line, hollow triangle

![Implementation](UmlArrowsDiagrams/Implementation.png)
```java
public class EmailNotification implements Notification { }
```

**Association (has a):** solid line, plain arrow

![Association](UmlArrowsDiagrams/Association.png)
```java
public class RemoteControl {
    private final Device device;     // stored in a field
}
```

**Aggregation (has a, weak):** solid line, hollow diamond at the whole

![Aggregation](UmlArrowsDiagrams/Aggregation.png)
```java
public class Team {
    private final List<Player> players;   // given from outside, players live on without the team
    public Team(List<Player> players) { this.players = players; }
}
```

**Composition (owns):** solid line, filled diamond at the whole

![Composition](UmlArrowsDiagrams/Composition.png)
```java
public class Folder {
    private final List<FileSystemItem> children = new ArrayList<>();   // the folder owns its children
}
```

**Dependency (uses):** dashed line, open arrow

![Dependency](UmlArrowsDiagrams/Dependency.png)
```java
public class EmailService {
    public Notification createNotification() {
        return new EmailNotification();     // used only inside the method, not stored
    }
}
```

## Other things you will see on the boxes

| Mark | Meaning |
|---|---|
| `«interface»` | The box is an interface |
| `«abstract»` | The box is an abstract class |
| `+` | public |
| `-` | private |
| `#` | protected |
| `~` | package-private (visible to the classes in the same package) |
| A label on an arrow (for example `creates`) | A short note on what the link means |
| Colours | Only a help for reading, such as blue for creators and green for products. They have no UML meaning. |
