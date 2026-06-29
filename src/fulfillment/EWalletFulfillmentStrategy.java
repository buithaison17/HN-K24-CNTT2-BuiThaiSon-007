package fulfillment;

import org.springframework.stereotype.Component;

@Component
public class EWalletFulfillmentStrategy implements FulfillmentStrategy {
    @Override
    public ProductType getProductType() {
        return ProductType.E_WALLET;
    }

    @Override
    public void fulfill(OrderItem item, User customer) {
        System.out.println("Topping up e-wallet for user: " + customer.getEmail() + " with product ID: " + item.getProductId());
    }
}
