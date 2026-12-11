// A concrete visitor: a new operation on shapes, without changing the shape classes.
public class AreaVisitor implements ShapeVisitor {
    @Override
    public void visit(Circle circle) {
        System.out.println("Circle area: " + Math.PI * circle.getRadius() * circle.getRadius());
    }

    @Override
    public void visit(Rectangle rectangle) {
        System.out.println("Rectangle area: " + rectangle.getWidth() * rectangle.getHeight());
    }
}
