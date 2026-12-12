import java.util.List;

// Runnable example of the Specification pattern.
public class Main {

    public static void main(String[] args) {
        List<Product> products = List.of(
                new Product("Phone", "Electronics", 500, 5),
                new Product("Cable", "Electronics", 10, 0),
                new Product("Laptop", "Electronics", 1200, 2),
                new Product("Desk", "Furniture", 150, 4));

        Specification<Product> electronics = new CategorySpecification("Electronics");
        Specification<Product> inStock = new InStockSpecification();
        Specification<Product> cheap = new PriceBelowSpecification(600);

        // Build one rule from small rules. The filter code does not change.
        Specification<Product> deal = electronics.and(inStock).and(cheap);
        print("Cheap electronics in stock", products, deal);

        // The same rules, combined another way.
        Specification<Product> outOfStockOrFurniture = inStock.not().or(new CategorySpecification("Furniture"));
        print("Out of stock or furniture", products, outOfStockOrFurniture);
    }

    private static void print(String title, List<Product> products, Specification<Product> spec) {
        System.out.println(title + ":");
        for (Product product : products) {
            if (spec.isSatisfiedBy(product)) {
                System.out.println("  " + product.name());
            }
        }
    }
}
