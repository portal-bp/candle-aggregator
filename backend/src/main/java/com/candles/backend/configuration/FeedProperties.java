package com.candles.backend.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@ConfigurationProperties(prefix = "feed")
public class FeedProperties {
    private Map<String, Double> basePrices;
    private Map<String, Double> volatility;

    public Map<String, Double> getBasePrices() { return basePrices; }
    public void setBasePrices(Map<String, Double> basePrices) { this.basePrices = basePrices; }

    public Map<String, Double> getVolatility() { return volatility; }
    public void setVolatility(Map<String, Double> volatility) { this.volatility = volatility; }
}
