// A concrete rule: there is at least one unit left.
public class InStockSpecification implements Specification<Product> {
    @Override
    public boolean isSatisfiedBy(Product product) {
        return product.stock() > 0;
    }
}
