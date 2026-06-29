package fulfillment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class FulfillmentApplication {
    public static void main(String[] args) {
        System.out.println("=== Initializing Order Fulfillment System ===");

        // 1. Create all strategies
        List<FulfillmentStrategy> strategies = Arrays.asList(
            new DigitalCourseFulfillmentStrategy(),
            new PhysicalStandardFulfillmentStrategy(),
            new PhysicalFragileFulfillmentStrategy(),
            new VoucherFulfillmentStrategy(),
            new EWalletFulfillmentStrategy()
        );

        // 2. Initialize factory
        FulfillmentStrategyFactory factory = new FulfillmentStrategyFactory(strategies);

        // 3. Initialize service
        OrderFulfillmentService service = new OrderFulfillmentService(factory);

        // 4. Create sample customer and items
        User customer = new User("customer@example.com");
        
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem("item-101", ProductType.DIGITAL_COURSE));
        items.add(new OrderItem("item-102", ProductType.PHYSICAL_STANDARD));
        items.add(new OrderItem("item-103", ProductType.PHYSICAL_FRAGILE));
        items.add(new OrderItem("item-104", ProductType.VOUCHER));
        items.add(new OrderItem("item-105", ProductType.E_WALLET));

        // Create paid order
        Order order = new Order("ord-9999", PaymentStatus.PAID, items);

        System.out.println("\n--- Processing Order " + order.getId() + " ---");
        try {
            FulfillmentResult result = service.processOrder(order, customer);
            System.out.println("\nFulfillment Result: " + result);
            System.out.println("Order Status: " + order.getStatus());
        } catch (Exception e) {
            System.err.println("Failed to process order: " + e.getMessage());
        }
    }
}
