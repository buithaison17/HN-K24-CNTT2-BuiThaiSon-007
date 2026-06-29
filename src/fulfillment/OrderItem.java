package fulfillment;

public class OrderItem {
    private String productId;
    private ProductType productType;

    public OrderItem(String productId, ProductType productType) {
        this.productId = productId;
        this.productType = productType;
    }

    public String getProductId() {
        return productId;
    }

    public ProductType getProductType() {
        return productType;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setProductType(ProductType productType) {
        this.productType = productType;
    }
}
