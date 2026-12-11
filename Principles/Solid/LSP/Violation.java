// Violation of Liskov Substitution Principle: a subclass cannot be used safely in place of its parent.
public class Violation {

    static class Rectangle {
        protected int width;
        protected int height;

        void setWidth(int width) { this.width = width; }
        void setHeight(int height) { this.height = height; }
        int area() { return width * height; }
    }

    // A square "is a" rectangle in maths, but here it changes the rules of Rectangle.
    static class Square extends Rectangle {
        @Override void setWidth(int width) {
            this.width = width;
            this.height = width;
        }

        @Override void setHeight(int height) {
            this.width = height;
            this.height = height;
        }
    }

    // Works for any Rectangle, so we expect 5 x 4 = 20.
    static void resizeAndPrint(Rectangle rectangle) {
        rectangle.setWidth(5);
        rectangle.setHeight(4);
        System.out.println("Expected 20, got " + rectangle.area());
    }

    public static void main(String[] args) {
        resizeAndPrint(new Rectangle());
        resizeAndPrint(new Square());   // prints 16: the caller is surprised
    }
}
