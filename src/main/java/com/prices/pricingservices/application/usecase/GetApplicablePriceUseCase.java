package com.prices.pricingservices.application.usecase;

import java.time.LocalDateTime;
import java.util.Comparator;

import org.springframework.stereotype.Service;

import com.prices.pricingservices.application.port.in.GetApplicablePriceQuery;
import com.prices.pricingservices.domain.exception.PriceNotFoundException;
import com.prices.pricingservices.domain.model.ApplicablePrice;
import com.prices.pricingservices.domain.model.PriceCandidate;
import com.prices.pricingservices.domain.port.out.PriceQueryPort;

@Service
public class GetApplicablePriceUseCase implements GetApplicablePriceQuery {

    private final PriceQueryPort priceQueryPort;

    public GetApplicablePriceUseCase(PriceQueryPort priceQueryPort) {
        this.priceQueryPort = priceQueryPort;
    }

    @Override
    public ApplicablePrice getApplicablePrice(LocalDateTime applicationDate, Long productId, Long brandId) {
        var candidates = priceQueryPort.findCandidates(applicationDate, productId, brandId);

        var best = candidates.stream().max(Comparator.comparingInt(PriceCandidate::priority).thenComparing(PriceCandidate::startDate))
                .orElseThrow(() -> new PriceNotFoundException(brandId, productId, applicationDate));

        return new ApplicablePrice(best.productId(), best.brandId(), best.priceList(), best.startDate(), best.endDate(), best.price(), best.currency());
    }
}