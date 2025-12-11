package com.cinema.strategy;

import org.springframework.stereotype.Component;

@Component("standardPricing")
public class StandardPricing implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice) {
        return basePrice;
    }
}
