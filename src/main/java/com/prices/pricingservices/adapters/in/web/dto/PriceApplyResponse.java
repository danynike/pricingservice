package com.prices.pricingservices.adapters.in.web.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PriceApplyResponse(Long productId, Long brandId, Long priceList, LocalDateTime startDate, LocalDateTime endDate, BigDecimal finalPrice,
        String currency) {
}