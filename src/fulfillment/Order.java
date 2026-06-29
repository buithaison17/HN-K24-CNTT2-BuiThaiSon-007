package fulfillment;

import java.util.List;

public class Order {
    private String id;
    private PaymentStatus paymentStatus;
    private List<OrderItem> items;
    private String status;

    public Order(String id, PaymentStatus paymentStatus, List<OrderItem> items) {
        this.id = id;
        this.paymentStatus = paymentStatus;
        this.items = items;
    }

    public String getId() {
        return id;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
