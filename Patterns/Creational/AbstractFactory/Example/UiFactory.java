// The abstract factory: one method for each product in the family.
public interface UiFactory {
    Button createButton();

    Checkbox createCheckbox();
}
