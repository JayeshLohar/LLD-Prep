// Runnable example of the Repository pattern.
public class Main {

    public static void main(String[] args) {
        UserRepository repository = new InMemoryUserRepository();
        UserService service = new UserService(repository);

        service.register(1, "Asha");
        service.register(2, "Ben");

        System.out.println(service.describe(1));
        System.out.println(service.describe(9));

        repository.delete(1);
        System.out.println("After delete: " + repository.findAll());
    }
}
