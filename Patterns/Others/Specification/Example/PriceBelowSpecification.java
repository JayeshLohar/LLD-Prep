// A concrete rule: the price is under a limit.
public class PriceBelowSpecification implements Specification<Product> {
    private final double limit;

    public PriceBelowSpecification(double limit) {
        this.limit = limit;
    }

    @Override
    public boolean isSatisfiedBy(Product product) {
        return product.price() < limit;
    }
}
