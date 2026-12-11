// The visitor: one method for each kind of shape.
public interface ShapeVisitor {
    void visit(Circle circle);

    void visit(Rectangle rectangle);
}
