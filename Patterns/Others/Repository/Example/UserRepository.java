import java.util.List;
import java.util.Optional;

// The repository interface: it looks like a collection of users.
// The rest of the app uses this, and never sees how or where users are stored.
public interface UserRepository {
    void save(User user);

    Optional<User> findById(int id);

    List<User> findAll();

    void delete(int id);
}
