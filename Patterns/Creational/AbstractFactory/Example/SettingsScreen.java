// The client: it only knows the interfaces, never a Light or Dark class.
public class SettingsScreen {
    private final Button saveButton;
    private final Checkbox notifyCheckbox;

    public SettingsScreen(UiFactory factory) {
        this.saveButton = factory.createButton();
        this.notifyCheckbox = factory.createCheckbox();
    }

    public void render() {
        saveButton.render();
        notifyCheckbox.render();
    }
}
