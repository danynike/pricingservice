package com.prices.pricingservices.domain.model;


import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApplicablePrice(Long productId, Long brandId, Long priceList, LocalDateTime startDate, LocalDateTime endDate, BigDecimal finalPrice,
        String currency) {
}