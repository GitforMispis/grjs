package com.cinema.strategy;

import org.springframework.stereotype.Component;

@Component("discountPricing")
public class DiscountPricing implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * 0.8; // Скидка 20%
    }
}
