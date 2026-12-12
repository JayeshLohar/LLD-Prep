# Repository

## What is Repository?
The Repository design pattern is a common design pattern for data access (it is not one of the 23 GoF patterns). It puts all reading and saving of one kind of object behind an interface that looks like a simple collection, so the rest of the app does not know where or how the data is stored.

Instead of `UserService` writing SQL, or reading a map directly, it calls `repository.save(user)` and `repository.findById(id)` on a `UserRepository`.

## When to use it
- Your business code should not know whether data lives in a database, a file, memory or a remote service.
- The same queries are needed in many places, and you want them in one place.
- You want to test business logic with a fake store, and no real database.

## Real-life example: storing users
An app has `User` objects. `UserService` registers users and looks them up.

Without the pattern, `UserService` holds the storage details itself: a map today, SQL tomorrow. If the storage changes, the service changes too, and every test needs the real storage.

With the pattern, `UserRepository` is an interface with `save`, `findById`, `findAll` and `delete`. `InMemoryUserRepository` implements it with a map. `UserService` gets a `UserRepository` in its constructor and only calls these four methods. It treats the repository like a list of users.

Later, the team moves to a database. You write `JdbcUserRepository implements UserRepository` and pass it in `Main`. `UserService` is not edited.

## Structure
![Repository class structure](Diagrams/ClassStructure.png)
- Blue is the client, orange is the repository interface, green is the concrete repository and purple is the entity. `UserService` depends on the interface, and `InMemoryUserRepository` implements it and stores `User` objects.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Components
1. **Entity (`User`)**
   - A plain object that the repository stores. It has an id.
2. **Repository interface (`UserRepository`)**
   - The collection-like contract: `save`, `findById`, `findAll`, `delete`.
   - It uses domain words and hides storage words (no SQL, no connections).
3. **Concrete repository (`InMemoryUserRepository`)**
   - Does the real storage work. Here it is a `HashMap`.
4. **Client (`UserService`)**
   - Business logic that depends only on the interface.
5. **Main (`Main`)**
   - Chooses the concrete repository and gives it to the service.

## Example
- [`Example/User.java`](Example/User.java): the entity.
- [`Example/UserRepository.java`](Example/UserRepository.java): the repository interface.
- [`Example/InMemoryUserRepository.java`](Example/InMemoryUserRepository.java): the map-based repository.
- [`Example/UserService.java`](Example/UserService.java): uses only the interface.
- [`Example/Main.java`](Example/Main.java): registers two users, finds one, looks for a missing one and deletes one.

Output:
```
User{id=1, name=Asha}
No user with id 9
After delete: [User{id=2, name=Ben}]
```

## Types of Repository
The idea is always "hide the storage behind a collection-like interface". There are two common shapes. The code in `Example/` uses type 1.

### 1. One repository per entity
```java
public interface UserRepository {
    void save(User user);
    Optional<User> findById(int id);
    List<User> findAll();
    void delete(int id);
}
// one more interface for each entity: OrderRepository, ProductRepository ...
```
**Explanation**
- Each kind of object has its own repository with the methods it needs. This is the style in `Example/`.

**Advantages:** clear and focused, and you can add queries that fit one entity (`findByEmail`).

**Disadvantages:** many similar interfaces, and the basic methods are repeated.

**Use case:** most apps.

### 2. Generic repository
```java
public interface Repository<T, ID> {
    void save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void delete(ID id);
}

public interface UserRepository extends Repository<User, Integer> {
    Optional<User> findByEmail(String email);     // extra query for users only
}
```
**Explanation**
- The basic methods are written once with generics, and each entity adds its own queries.

**Advantages:** less repeated code.

**Disadvantages:** one shared interface can force methods that some entities do not need (for example, a read-only entity that cannot be deleted).

**Use case:** many entities with the same basic operations.

### Comparison summary
| Type | Basic methods | Extra queries | Best use case |
|---|---|---|---|
| 1. One per entity | Written for each entity | ✅ Easy to add | Most apps, few entities |
| 2. Generic | Written once | ✅ Added in the sub-interface | Many entities with the same operations |

## Benefits
- Business code is separate from storage code, so you can change the storage without editing the service.
- Easy to test: use an in-memory or fake repository.
- Queries live in one place, not spread over the app.
- The interface speaks in domain words (`findById`), not in database words.

## Limitations
- Do not use it for a tiny app with one simple store. It is an extra layer.
- **Leaky abstraction.** Some queries are hard to hide behind a simple interface (joins, paging, sorting). The interface can grow big.
- **Extra code.** Each entity needs an interface and at least one implementation.
- **Not free of cost.** Some frameworks (such as Spring Data) already give you a repository, so writing your own on top can be duplicate work.
- **Easy to misuse.** If the repository returns database objects or takes SQL strings, the storage details leak out and the benefit is lost.
- Do not confuse it with DAO: a repository is shaped like a collection of domain objects, while a DAO is shaped like the database tables.

## Design principles: what breaks without it

| Principle | Without the pattern | With the pattern |
|---|---|---|
| [Dependency Inversion (DIP)](../../../Principles/Solid/DIP/) | `UserService` holds the map (or the SQL) itself, so the business logic depends on storage details. | `UserService` depends on the `UserRepository` interface only. |
| [Single Responsibility (SRP)](../../../Principles/Solid/SRP/) | `UserService` has two jobs: the user rules, and how users are stored. | Storage lives in `InMemoryUserRepository`, and the service only holds the rules. |
| [Open/Closed (OCP)](../../../Principles/Solid/OCP/) | Moving to a database means editing `UserService`. | You write `JdbcUserRepository` and pass it in `Main`. `UserService` is not edited. |

## Key notes
- **The key line:** "the repository looks like an in-memory collection of domain objects".
- **Look-alikes:** DAO is closer to the database and its tables, while Repository is closer to the domain. Factory creates objects, Repository stores and finds them. Dependency Injection is usually how the service gets its repository.
- **Real-world examples:** Spring Data's `JpaRepository` and `CrudRepository`, JPA's `EntityManager` used behind a repository, and the repositories in Domain-Driven Design.
- **In an interview:** show the service full of storage code, then move it behind a `Repository` interface: "the service asks for users like from a list, and does not know how they are stored". Good fits in LLD problems: library, hotel and ticket booking, any problem that stores users, orders or items.

## Used in problems
<!-- USED-IN:START -->
_Not used in any problem yet._
<!-- USED-IN:END -->
