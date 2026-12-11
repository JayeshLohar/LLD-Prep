// Another concrete visitor: one more operation, and Circle and Rectangle stay the same.
public class PerimeterVisitor implements ShapeVisitor {
    @Override
    public void visit(Circle circle) {
        System.out.println("Circle perimeter: " + 2 * Math.PI * circle.getRadius());
    }

    @Override
    public void visit(Rectangle rectangle) {
        System.out.println("Rectangle perimeter: " + 2 * (rectangle.getWidth() + rectangle.getHeight()));
    }
}
