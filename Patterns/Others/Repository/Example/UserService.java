// The client: business logic that depends only on the UserRepository interface.
public class UserService {
    private final UserRepository repository;

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public void register(int id, String name) {
        repository.save(new User(id, name));
    }

    public String describe(int id) {
        return repository.findById(id)
                .map(User::toString)
                .orElse("No user with id " + id);
    }
}
