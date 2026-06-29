package fulfillment;

import org.springframework.stereotype.Component;

@Component
public class VoucherFulfillmentStrategy implements FulfillmentStrategy {
    @Override
    public ProductType getProductType() {
        return ProductType.VOUCHER;
    }

    @Override
    public void fulfill(OrderItem item, User customer) {
        System.out.println("Generating voucher code for item: " + item.getProductId());
        System.out.println("Sending voucher via email to " + customer.getEmail());
    }
}
