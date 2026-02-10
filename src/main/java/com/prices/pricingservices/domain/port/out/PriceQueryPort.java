package com.prices.pricingservices.domain.port.out;

import java.time.LocalDateTime;
import java.util.List;

import com.prices.pricingservices.domain.model.PriceCandidate;

public interface PriceQueryPort {
    List<PriceCandidate> findCandidates(LocalDateTime applicationDate, Long productId, Long brandId);

}