package fulfillment;

public class FulfillmentResult {
    private String orderId;
    private String status;

    public FulfillmentResult(String orderId, String status) {
        this.orderId = orderId;
        this.status = status;
    }

    public String getOrderId() {
        return orderId;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "FulfillmentResult{" +
                "orderId='" + orderId + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
