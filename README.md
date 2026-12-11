# LLD Prep

> Low-Level Design for interviews, explained in simple words, with runnable Java code and class diagrams.

## Table of Contents

- [About](#about)
- [Design Principles](#design-principles)
- [Design Patterns](#design-patterns)
- [LLD Problems](#lld-problems)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
- [Progress Tracker](#progress-tracker)
- [How to Study](#how-to-study)

## About

LLD Prep is a study guide for Low-Level Design interviews. It teaches the design principles, the design patterns and 46 classic LLD problems, all in Java.

- Every topic is explained in plain language, with interview talking points at the end.
- Every example is runnable Java, with one class per file.
- Patterns come with class diagrams and link to the problems that use them.


## Design Principles

Each principle has a short explanation, a `Violation.java` that shows the problem and a `Refactored.java` that fixes it.

| Principle | In one line |
|---|---|
| [Single Responsibility (SRP)](Principles/Solid/SRP/) | One class should have one reason to change. |
| [Open/Closed (OCP)](Principles/Solid/OCP/) | Add new behavior without editing code that already works. |
| [Liskov Substitution (LSP)](Principles/Solid/LSP/) | A child class must work wherever its parent is used. |
| [Interface Segregation (ISP)](Principles/Solid/ISP/) | Prefer small interfaces over one big one. |
| [Dependency Inversion (DIP)](Principles/Solid/DIP/) | Depend on interfaces, not on concrete classes. |
| [DRY](Principles/DryKissYagni/DRY/) | Keep each piece of knowledge in one place. |
| [KISS](Principles/DryKissYagni/KISS/) | Choose the simplest solution that works. |
| [YAGNI](Principles/DryKissYagni/YAGNI/) | Do not build what you do not need yet. |
| [Composition over Inheritance](Principles/CompositionOverInheritance/) | Build behavior from small parts ("has a") instead of inheriting it ("is a"). |


## Design Patterns

Each pattern has an explanation, a runnable example and a class diagram.

Not sure what an arrow in a diagram means? See [How to read the UML arrows](UmlArrows.md).

<details>
<summary><b>Creational</b>: How objects are created</summary>

| Pattern | In one line |
|---|---|
| [Singleton](Patterns/Creational/Singleton/) | One instance of a class, with one place to get it. |
| [Factory Method](Patterns/Creational/FactoryMethod/) | A method that lets subclasses choose which object to create. |
| [Abstract Factory](Patterns/Creational/AbstractFactory/) | Create whole families of matching objects. |
| [Builder](Patterns/Creational/Builder/) | Build a complex object step by step. |
| [Prototype](Patterns/Creational/Prototype/) | Create a new object by copying an existing one. |

</details>

<details>
<summary><b>Structural</b>: How objects and classes fit together</summary>

| Pattern | In one line |
|---|---|
| [Adapter](Patterns/Structural/Adapter/) | Make an incompatible interface fit the one you need. |
| [Bridge](Patterns/Structural/Bridge/) | Separate an abstraction from its implementation so both can change. |
| [Composite](Patterns/Structural/Composite/) | Treat one object and a tree of objects in the same way. |
| [Decorator](Patterns/Structural/Decorator/) | Add behavior to an object by wrapping it. |
| [Facade](Patterns/Structural/Facade/) | Give one simple interface to a complex subsystem. |
| [Flyweight](Patterns/Structural/Flyweight/) | Share common data between many objects to save memory. |
| [Proxy](Patterns/Structural/Proxy/) | A stand-in that controls access to another object. |

</details>

<details>
<summary><b>Behavioral</b>: How objects work together and share responsibility</summary>

| Pattern | In one line |
|---|---|
| [Strategy](Patterns/Behavioral/Strategy/) | Swap algorithms at run time. |
| [Observer](Patterns/Behavioral/Observer/) | Notify many objects when one object changes. |
| [Command](Patterns/Behavioral/Command/) | Turn a request into an object (for undo, queues and logs). |
| [State](Patterns/Behavioral/State/) | Change an object's behavior when its state changes. |
| [Template Method](Patterns/Behavioral/TemplateMethod/) | Fix the steps of an algorithm and let subclasses fill in some of them. |
| [Chain Of Responsibility](Patterns/Behavioral/ChainOfResponsibility/) | Pass a request along a chain of handlers. |
| [Iterator](Patterns/Behavioral/Iterator/) | Walk through a collection without knowing how it is built. |
| [Mediator](Patterns/Behavioral/Mediator/) | One object coordinates how the others talk to each other. |
| [Memento](Patterns/Behavioral/Memento/) | Save and restore an object's state. |
| [Visitor](Patterns/Behavioral/Visitor/) | Add new operations to classes without changing them. |
| [Interpreter](Patterns/Behavioral/Interpreter/) | Define a small language and evaluate it. |

</details>

<details>
<summary><b>Others</b>: Useful patterns outside the classic 23</summary>

| Pattern | In one line |
|---|---|
| [Dependency Injection](Patterns/Others/DependencyInjection/) | Give an object its dependencies from outside. |
| [Repository](Patterns/Others/Repository/) | Hide data storage behind a collection-like interface. |
| [Null Object](Patterns/Others/NullObject/) | Use a do-nothing object instead of null. |
| [Object Pool](Patterns/Others/ObjectPool/) | Reuse costly objects instead of creating new ones. |
| [Producer-Consumer](Patterns/Others/ProducerConsumer/) | Hand work between threads through a queue. |
| [Specification](Patterns/Others/Specification/) | Combine business rules as small reusable objects. |

</details>

## LLD Problems

46 classic problems in 7 categories, with the patterns each one uses.

<details>
<summary><b>Games and Basics</b> (6 problems)</summary>

| # | Problem | Difficulty | Patterns used |
|---|---|---|---|
| 01 | [Tic-Tac-Toe (N×N)](Problems/GamesAndBasics/TicTacToe/) | Easy | [Strategy](Patterns/Behavioral/Strategy/), [Factory Method](Patterns/Creational/FactoryMethod/) |
| 02 | [Snake and Ladder](Problems/GamesAndBasics/SnakeAndLadder/) | Easy | [Strategy](Patterns/Behavioral/Strategy/), [Factory Method](Patterns/Creational/FactoryMethod/) |
| 03 | [Chess](Problems/GamesAndBasics/Chess/) | Easy | [Factory Method](Patterns/Creational/FactoryMethod/), [Strategy](Patterns/Behavioral/Strategy/), [Command](Patterns/Behavioral/Command/) |
| 04 | [Parking Lot](Problems/GamesAndBasics/ParkingLot/) | Easy | [Strategy](Patterns/Behavioral/Strategy/), [Factory Method](Patterns/Creational/FactoryMethod/), [Singleton](Patterns/Creational/Singleton/), [Observer](Patterns/Behavioral/Observer/) |
| 05 | [Library Management](Problems/GamesAndBasics/LibraryManagement/) | Easy | [Repository](Patterns/Others/Repository/), [Observer](Patterns/Behavioral/Observer/), [Strategy](Patterns/Behavioral/Strategy/) |
| 06 | [Cricbuzz / Cricket Scoreboard](Problems/GamesAndBasics/CricbuzzScoreboard/) | Easy | [Observer](Patterns/Behavioral/Observer/), [Strategy](Patterns/Behavioral/Strategy/) |

</details>

<details>
<summary><b>State Machines</b> (3 problems)</summary>

| # | Problem | Difficulty | Patterns used |
|---|---|---|---|
| 07 | [Vending Machine](Problems/StateMachines/VendingMachine/) | Easy | [State](Patterns/Behavioral/State/), [Singleton](Patterns/Creational/Singleton/) |
| 08 | [ATM](Problems/StateMachines/Atm/) | Easy | [State](Patterns/Behavioral/State/), [Chain Of Responsibility](Patterns/Behavioral/ChainOfResponsibility/) |
| 09 | [Elevator System](Problems/StateMachines/ElevatorSystem/) | Easy | [State](Patterns/Behavioral/State/), [Strategy](Patterns/Behavioral/Strategy/), [Observer](Patterns/Behavioral/Observer/) |

</details>

<details>
<summary><b>Backend Infrastructure</b> (12 problems)</summary>

| # | Problem | Difficulty | Patterns used |
|---|---|---|---|
| 10 | [LRU Cache](Problems/BackendInfra/LruCache/) | Medium | [Strategy](Patterns/Behavioral/Strategy/) |
| 11 | [In-memory Key-Value Store](Problems/BackendInfra/KeyValueStore/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Command](Patterns/Behavioral/Command/), [Memento](Patterns/Behavioral/Memento/) |
| 12 | [Rate Limiter](Problems/BackendInfra/RateLimiter/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Factory Method](Patterns/Creational/FactoryMethod/) |
| 13 | [Logger Framework](Problems/BackendInfra/LoggerFramework/) | Medium | [Singleton](Patterns/Creational/Singleton/), [Chain Of Responsibility](Patterns/Behavioral/ChainOfResponsibility/), [Strategy](Patterns/Behavioral/Strategy/) |
| 14 | [Pub-Sub / Message Queue](Problems/BackendInfra/PubSubMessageQueue/) | Medium | [Observer](Patterns/Behavioral/Observer/), [Mediator](Patterns/Behavioral/Mediator/) |
| 15 | [Task Scheduler](Problems/BackendInfra/TaskScheduler/) | Medium | [Command](Patterns/Behavioral/Command/), [Strategy](Patterns/Behavioral/Strategy/), [Producer-Consumer](Patterns/Others/ProducerConsumer/) |
| 16 | [Notification System](Problems/BackendInfra/NotificationSystem/) | Medium | [Observer](Patterns/Behavioral/Observer/), [Factory Method](Patterns/Creational/FactoryMethod/), [Strategy](Patterns/Behavioral/Strategy/), [Decorator](Patterns/Structural/Decorator/) |
| 17 | [In-memory File System](Problems/BackendInfra/InMemoryFileSystem/) | Medium | [Composite](Patterns/Structural/Composite/), [Iterator](Patterns/Behavioral/Iterator/) |
| 18 | [Text Editor (Undo/Redo)](Problems/BackendInfra/TextEditorUndoRedo/) | Medium | [Command](Patterns/Behavioral/Command/), [Memento](Patterns/Behavioral/Memento/) |
| 19 | [Spreadsheet (Excel)](Problems/BackendInfra/Spreadsheet/) | Hard | [Observer](Patterns/Behavioral/Observer/), [Interpreter](Patterns/Behavioral/Interpreter/), [Composite](Patterns/Structural/Composite/) |
| 20 | [URL Shortener](Problems/BackendInfra/UrlShortener/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Factory Method](Patterns/Creational/FactoryMethod/) |
| 21 | [Load Balancer](Problems/BackendInfra/LoadBalancer/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Proxy](Patterns/Structural/Proxy/) |

</details>

<details>
<summary><b>Business Domains</b> (14 problems)</summary>

| # | Problem | Difficulty | Patterns used |
|---|---|---|---|
| 22 | [Splitwise](Problems/BusinessDomains/Splitwise/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Factory Method](Patterns/Creational/FactoryMethod/), [Observer](Patterns/Behavioral/Observer/) |
| 23 | [BookMyShow](Problems/BusinessDomains/Bookmyshow/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Observer](Patterns/Behavioral/Observer/), [Singleton](Patterns/Creational/Singleton/) |
| 24 | [Hotel Booking](Problems/BusinessDomains/HotelBooking/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Repository](Patterns/Others/Repository/) |
| 25 | [Meeting Room Scheduler](Problems/BusinessDomains/MeetingRoomScheduler/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Observer](Patterns/Behavioral/Observer/) |
| 26 | [Calendar (Google Calendar)](Problems/BusinessDomains/Calendar/) | Medium | [Observer](Patterns/Behavioral/Observer/), [Builder](Patterns/Creational/Builder/), [Iterator](Patterns/Behavioral/Iterator/) |
| 27 | [Uber / Ola](Problems/BusinessDomains/UberRideSharing/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Observer](Patterns/Behavioral/Observer/), [State](Patterns/Behavioral/State/) |
| 28 | [Food Delivery (Swiggy)](Problems/BusinessDomains/FoodDelivery/) | Medium | [State](Patterns/Behavioral/State/), [Observer](Patterns/Behavioral/Observer/), [Strategy](Patterns/Behavioral/Strategy/) |
| 29 | [Shopping Cart + Order Management](Problems/BusinessDomains/ShoppingCartOrderMgmt/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Observer](Patterns/Behavioral/Observer/), [Facade](Patterns/Structural/Facade/) |
| 30 | [Coupon / Discount Engine](Problems/BusinessDomains/CouponDiscountEngine/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Chain Of Responsibility](Patterns/Behavioral/ChainOfResponsibility/), [Specification](Patterns/Others/Specification/), [Decorator](Patterns/Structural/Decorator/) |
| 31 | [Payment Gateway](Problems/BusinessDomains/PaymentGateway/) | Medium | [Adapter](Patterns/Structural/Adapter/), [Strategy](Patterns/Behavioral/Strategy/), [Factory Method](Patterns/Creational/FactoryMethod/), [State](Patterns/Behavioral/State/) |
| 32 | [Digital Wallet](Problems/BusinessDomains/DigitalWallet/) | Medium | [Command](Patterns/Behavioral/Command/), [Observer](Patterns/Behavioral/Observer/), [State](Patterns/Behavioral/State/) |
| 33 | [Stock Exchange / Order Matching](Problems/BusinessDomains/StockExchangeOrderMatching/) | Hard | [Strategy](Patterns/Behavioral/Strategy/), [Observer](Patterns/Behavioral/Observer/), [Command](Patterns/Behavioral/Command/) |
| 34 | [Amazon Locker](Problems/BusinessDomains/AmazonLocker/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [State](Patterns/Behavioral/State/) |
| 35 | [Subscription System](Problems/BusinessDomains/SubscriptionSystem/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [State](Patterns/Behavioral/State/), [Observer](Patterns/Behavioral/Observer/) |

</details>

<details>
<summary><b>Social and Content</b> (6 problems)</summary>

| # | Problem | Difficulty | Patterns used |
|---|---|---|---|
| 36 | [Twitter / News Feed](Problems/SocialAndContent/TwitterNewsFeed/) | Medium | [Observer](Patterns/Behavioral/Observer/), [Strategy](Patterns/Behavioral/Strategy/) |
| 37 | [Chat Application (WhatsApp)](Problems/SocialAndContent/ChatApplication/) | Medium | [Observer](Patterns/Behavioral/Observer/), [Mediator](Patterns/Behavioral/Mediator/) |
| 38 | [Stack Overflow](Problems/SocialAndContent/StackOverflow/) | Medium | [Observer](Patterns/Behavioral/Observer/), [Composite](Patterns/Structural/Composite/), [Strategy](Patterns/Behavioral/Strategy/) |
| 39 | [Music Player (Spotify)](Problems/SocialAndContent/MusicPlayer/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Iterator](Patterns/Behavioral/Iterator/), [Command](Patterns/Behavioral/Command/), [Singleton](Patterns/Creational/Singleton/) |
| 40 | [Jira / Task Management](Problems/SocialAndContent/JiraTaskManagement/) | Medium | [State](Patterns/Behavioral/State/), [Observer](Patterns/Behavioral/Observer/), [Builder](Patterns/Creational/Builder/) |
| 41 | [Online Judge (LeetCode)](Problems/SocialAndContent/OnlineJudge/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Command](Patterns/Behavioral/Command/), [Producer-Consumer](Patterns/Others/ProducerConsumer/) |

</details>

<details>
<summary><b>Security</b> (1 problem)</summary>

| # | Problem | Difficulty | Patterns used |
|---|---|---|---|
| 42 | [Auth + RBAC System](Problems/Security/AuthRbacSystem/) | Medium | [Strategy](Patterns/Behavioral/Strategy/), [Proxy](Patterns/Structural/Proxy/), [Chain Of Responsibility](Patterns/Behavioral/ChainOfResponsibility/), [Singleton](Patterns/Creational/Singleton/) |

</details>

<details>
<summary><b>Concurrency</b> (4 problems)</summary>

| # | Problem | Difficulty | Patterns used |
|---|---|---|---|
| 43 | [Producer–Consumer / Blocking Queue](Problems/Concurrency/ProducerConsumer/) | Hard | [Producer-Consumer](Patterns/Others/ProducerConsumer/) |
| 44 | [Thread-safe Cache](Problems/Concurrency/ThreadSafeCache/) | Hard | [Proxy](Patterns/Structural/Proxy/), [Decorator](Patterns/Structural/Decorator/) |
| 45 | [Thread Pool / Task Executor](Problems/Concurrency/ThreadPoolExecutor/) | Hard | [Object Pool](Patterns/Others/ObjectPool/), [Command](Patterns/Behavioral/Command/), [Producer-Consumer](Patterns/Others/ProducerConsumer/) |
| 46 | [Multithreaded Web Crawler](Problems/Concurrency/MultithreadedWebCrawler/) | Hard | [Producer-Consumer](Patterns/Others/ProducerConsumer/), [Strategy](Patterns/Behavioral/Strategy/) |

</details>

## Project Structure

```text
LLD/
├── Principles/
│   ├── Solid/
│   ├── DryKissYagni/
│   └── CompositionOverInheritance/
├── Patterns/
│   ├── Creational/
│   ├── Structural/
│   ├── Behavioral/
│   └── Others/
├── Problems/
│   ├── GamesAndBasics/
│   ├── StateMachines/
│   ├── BackendInfra/
│   ├── BusinessDomains/
│   ├── SocialAndContent/
│   ├── Security/
│   └── Concurrency/
├── Templates/
├── Diagrams/
├── UmlArrows.md
└── LLD-Prep-Tracker.html
```

## Getting Started

**Prerequisite:** a JDK, Java 11 or newer.

Run a pattern example from its `Example` folder:

```
javac *.java
java Main
```

Run a principle by compiling its two files and running each one:

```
javac Violation.java Refactored.java
java Violation
java Refactored
```

## Progress Tracker

[`LLD-Prep-Tracker.html`](LLD-Prep-Tracker.html) is a single-page checklist to track your progress through the problems. Open the file in any browser. It needs no install and no server.

- Your progress is saved in your browser (`localStorage`), so it stays on your machine and is not stored in the repo.
- It loads two fonts from Google Fonts. Without internet it still works and uses your system fonts.

## How to Study

1. **Principles first.** They are the reasons behind every pattern.
2. **Then patterns.** Read one, run its example and look at its diagram.
3. **Then problems.** Design one yourself, then compare it with the solution and the patterns it uses.
