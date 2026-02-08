package com.prices.pricingservices.application.usecase;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.prices.pricingservices.application.port.in.GetApplicablePriceQuery;
import com.prices.pricingservices.domain.model.ApplicablePrice;
import com.prices.pricingservices.domain.port.out.PriceQueryPort;

@Service
public class GetApplicablePriceUseCase implements GetApplicablePriceQuery {

    private final PriceQueryPort priceQueryPort;

    public GetApplicablePriceUseCase(PriceQueryPort priceQueryPort) {
        this.priceQueryPort = priceQueryPort;
    }

    @Override
    public ApplicablePrice getApplicablePrice(LocalDateTime applicationDate, Long productId, Long brandId) {
        return priceQueryPort.findApplicablePrice(applicationDate, productId, brandId).orElseThrow(
                () -> new IllegalArgumentException("No price found for brandId=%d productId=%d at %s".formatted(brandId, productId, applicationDate)));
    }
}