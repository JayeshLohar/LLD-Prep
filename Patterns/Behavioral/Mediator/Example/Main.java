// Runnable example of the Mediator pattern.
public class Main {

    public static void main(String[] args) {
        ChatMediator room = new ChatRoom();

        User asha = new User("Asha", room);
        User ben = new User("Ben", room);
        User chen = new User("Chen", room);

        // Nobody holds a reference to another user. All messages go through the room.
        asha.send("Hello all");
        System.out.println("---");
        ben.send("Hi Asha");
    }
}
