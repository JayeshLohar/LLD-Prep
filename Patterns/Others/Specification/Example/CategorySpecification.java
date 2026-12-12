// A concrete rule: the product is in a given category.
public class CategorySpecification implements Specification<Product> {
    private final String category;

    public CategorySpecification(String category) {
        this.category = category;
    }

    @Override
    public boolean isSatisfiedBy(Product product) {
        return product.category().equals(category);
    }
}
