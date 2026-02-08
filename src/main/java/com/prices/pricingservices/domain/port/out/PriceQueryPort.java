package com.prices.pricingservices.domain.port.out;

import java.time.LocalDateTime;
import java.util.Optional;

import com.prices.pricingservices.domain.model.ApplicablePrice;

public interface PriceQueryPort {
    Optional<ApplicablePrice> findApplicablePrice(LocalDateTime applicationDate, Long productId, Long brandId);
}