// Runnable example of the Interpreter pattern.
public class Main {

    public static void main(String[] args) {
        // The sentence "x + 10 - y" as a tree of objects. A parser would normally build it.
        Expression expression = new SubtractExpression(
                new AddExpression(new VariableExpression("x"), new NumberExpression(10)),
                new VariableExpression("y"));

        Context context = new Context();
        context.set("x", 5);
        context.set("y", 3);
        System.out.println("x + 10 - y with x=5, y=3  ->  " + expression.interpret(context));

        // The same tree gives a new answer for new values.
        context.set("x", 20);
        context.set("y", 8);
        System.out.println("x + 10 - y with x=20, y=8 ->  " + expression.interpret(context));
    }
}
