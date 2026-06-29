package fulfillment;

import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class FulfillmentStrategyFactory {
    private final Map<ProductType, FulfillmentStrategy> strategyMap;

    public FulfillmentStrategyFactory(List<FulfillmentStrategy> strategies) {
        this.strategyMap = new EnumMap<>(ProductType.class);
        for (FulfillmentStrategy strategy : strategies) {
            if (strategyMap.put(strategy.getProductType(), strategy) != null) {
                throw new IllegalStateException("Duplicate strategy registered for product type: " + strategy.getProductType());
            }
        }
    }

    public FulfillmentStrategy getStrategy(ProductType productType) {
        FulfillmentStrategy strategy = strategyMap.get(productType);
        if (strategy == null) {
            throw new IllegalArgumentException("No fulfillment strategy registered for product type: " + productType);
        }
        return strategy;
    }
}
