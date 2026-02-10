package com.prices.pricingservices.adapters.out;


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;

import com.prices.pricingservices.adapters.out.persistence.jpa.PriceEntity;
import com.prices.pricingservices.adapters.out.persistence.jpa.SpringDataPriceRepository;
import com.prices.pricingservices.domain.model.PriceCandidate;
import com.prices.pricingservices.domain.port.out.PriceQueryPort;

@Component
public class PriceJpaAdapter implements PriceQueryPort {

    private final SpringDataPriceRepository repository;

    public PriceJpaAdapter(SpringDataPriceRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<PriceCandidate> findCandidates(LocalDateTime applicationDate, Long productId, Long brandId) {
        return repository.findByBrandIdAndProductIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(brandId, productId, applicationDate, applicationDate)
                .stream().map(this::toCandidate).toList();
    }

    private PriceCandidate toCandidate(PriceEntity e) {
        return new PriceCandidate(e.getProductId(), e.getBrandId(), e.getPriceList(), e.getStartDate(), e.getEndDate(), e.getPriority(), e.getPrice(),
                e.getCurrency());
    }
}