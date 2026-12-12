// The item the rules are checked against.
public class Product {
    private final String name;
    private final String category;
    private final double price;
    private final int stock;

    public Product(String name, String category, double price, int stock) {
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    public String name() {
        return name;
    }

    public String category() {
        return category;
    }

    public double price() {
        return price;
    }

    public int stock() {
        return stock;
    }
}
