package fulfillment;

import org.springframework.stereotype.Service;

@Service
public class OrderFulfillmentService {
    private final FulfillmentStrategyFactory factory;

    public OrderFulfillmentService(FulfillmentStrategyFactory factory) {
        this.factory = factory;
    }

    public FulfillmentResult processOrder(Order order, User customer) {
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new RuntimeException("Order is not paid yet");
        }

        if ("FULFILLED".equals(order.getStatus())) {
            throw new IllegalStateException("Order has already been fulfilled");
        }

        for (OrderItem item : order.getItems()) {
            FulfillmentStrategy strategy = factory.getStrategy(item.getProductType());
            strategy.fulfill(item, customer);
        }

        order.setStatus("FULFILLED");
        return new FulfillmentResult(order.getId(), "SUCCESS");
    }
}
