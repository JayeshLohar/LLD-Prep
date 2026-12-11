// Runnable example of the Command pattern.
public class Main {

    public static void main(String[] args) {
        Light light = new Light();
        RemoteControl remote = new RemoteControl();

        // The remote runs commands. It does not know about Light.
        remote.press(new LightOnCommand(light));
        remote.press(new LightOffCommand(light));

        System.out.println("--- undo ---");
        remote.undo();
        remote.undo();
        remote.undo();
    }
}
