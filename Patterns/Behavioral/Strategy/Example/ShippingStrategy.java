// The strategy: any way of working out the shipping cost.
public interface ShippingStrategy {
    double cost(double weightKg);
}
