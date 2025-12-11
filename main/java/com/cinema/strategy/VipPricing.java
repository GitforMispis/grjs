package com.cinema.strategy;

import org.springframework.stereotype.Component;

@Component("vipPricing")
public class VipPricing implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice) {
        return basePrice * 1.5; // VIP места дороже на 50%
    }
}