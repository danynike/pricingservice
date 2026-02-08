package com.prices.pricingservices.application.port.in;

import java.time.LocalDateTime;

import com.prices.pricingservices.domain.model.ApplicablePrice;

public interface GetApplicablePriceQuery {
    ApplicablePrice getApplicablePrice(LocalDateTime applicationDate, Long productId, Long brandId);
}