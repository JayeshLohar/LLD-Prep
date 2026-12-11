import java.util.List;

// Runnable example of the Visitor pattern.
public class Main {

    public static void main(String[] args) {
        List<Shape> shapes = List.of(new Circle(1.0), new Rectangle(2.0, 3.0));

        // The same shapes, two different operations.
        ShapeVisitor area = new AreaVisitor();
        for (Shape shape : shapes) {
            shape.accept(area);
        }

        System.out.println("---");

        ShapeVisitor perimeter = new PerimeterVisitor();
        for (Shape shape : shapes) {
            shape.accept(perimeter);
        }
    }
}
