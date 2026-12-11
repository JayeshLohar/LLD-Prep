// Refactored version following Liskov Substitution Principle: no subclass breaks its parent's promise.
public class Refactored {

    // Both shapes promise only what they can really keep: they have an area.
    interface Shape {
        int area();
    }

    static class Rectangle implements Shape {
        private final int width;
        private final int height;

        Rectangle(int width, int height) {
            this.width = width;
            this.height = height;
        }

        public int area() { return width * height; }
    }

    static class Square implements Shape {
        private final int side;

        Square(int side) { this.side = side; }

        public int area() { return side * side; }
    }

    static void printArea(Shape shape) {
        System.out.println("Area: " + shape.area());
    }

    public static void main(String[] args) {
        printArea(new Rectangle(5, 4));
        printArea(new Square(4));
    }
}
