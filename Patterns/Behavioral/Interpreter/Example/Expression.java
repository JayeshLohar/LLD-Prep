// The abstract expression: every part of the language can be evaluated.
public interface Expression {
    int interpret(Context context);
}
