package fulfillment;

import org.springframework.stereotype.Component;

@Component
public class PhysicalFragileFulfillmentStrategy implements FulfillmentStrategy {
    @Override
    public ProductType getProductType() {
        return ProductType.PHYSICAL_FRAGILE;
    }

    @Override
    public void fulfill(OrderItem item, User customer) {
        System.out.println("Applying special bubble wrap packaging...");
        System.out.println("Booking specialized fragile courier for item: " + item.getProductId());
        System.out.println("Adding extra shipping insurance...");
    }
}
