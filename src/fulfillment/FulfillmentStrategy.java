package fulfillment;

public interface FulfillmentStrategy {
    ProductType getProductType();
    void fulfill(OrderItem item, User customer);
}
