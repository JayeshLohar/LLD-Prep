// Subsystem class 1: keeps stock.
public class InventoryService {
    public boolean reserve(String orderId) {
        System.out.println("[Inventory] reserved items for " + orderId);
        return true;
    }

    public void release(String orderId) {
        System.out.println("[Inventory] released items for " + orderId);
    }
}
