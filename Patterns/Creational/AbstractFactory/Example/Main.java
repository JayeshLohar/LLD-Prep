// Runnable example of the Abstract Factory pattern.
public class Main {

    public static void main(String[] args) {
        System.out.println("-- Light theme --");
        new SettingsScreen(new LightUiFactory()).render();

        System.out.println("-- Dark theme --");
        new SettingsScreen(new DarkUiFactory()).render();
    }
}
