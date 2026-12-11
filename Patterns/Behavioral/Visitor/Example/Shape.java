// The element: a shape that accepts a visitor.
public interface Shape {
    void accept(ShapeVisitor visitor);
}
