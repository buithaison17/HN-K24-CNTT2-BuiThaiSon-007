package fulfillment;

import org.springframework.stereotype.Component;

@Component
public class PhysicalStandardFulfillmentStrategy implements FulfillmentStrategy {
    @Override
    public ProductType getProductType() {
        return ProductType.PHYSICAL_STANDARD;
    }

    @Override
    public void fulfill(OrderItem item, User customer) {
        System.out.println("Generating shipping label for standard delivery...");
        System.out.println("Deducting inventory in warehouse for item: " + item.getProductId());
    }
}
