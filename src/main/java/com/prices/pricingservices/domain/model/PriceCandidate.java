package com.prices.pricingservices.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceCandidate(Long productId, Long brandId, Long priceList, LocalDateTime startDate, LocalDateTime endDate, int priority, BigDecimal price,
        String currency) {
}
