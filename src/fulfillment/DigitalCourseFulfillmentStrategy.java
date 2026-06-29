package fulfillment;

import org.springframework.stereotype.Component;

@Component
public class DigitalCourseFulfillmentStrategy implements FulfillmentStrategy {
    @Override
    public ProductType getProductType() {
        return ProductType.DIGITAL_COURSE;
    }

    @Override
    public void fulfill(OrderItem item, User customer) {
        System.out.println("Granting access to course ID: " + item.getProductId());
        System.out.println("Sending email with login credentials to " + customer.getEmail());
    }
}
