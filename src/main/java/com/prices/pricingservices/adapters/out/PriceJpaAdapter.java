package com.prices.pricingservices.adapters.out;


import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.prices.pricingservices.adapters.out.persistence.jpa.PriceEntity;
import com.prices.pricingservices.adapters.out.persistence.jpa.SpringDataPriceRepository;
import com.prices.pricingservices.domain.model.ApplicablePrice;
import com.prices.pricingservices.domain.port.out.PriceQueryPort;

@Component
public class PriceJpaAdapter implements PriceQueryPort {

    private final SpringDataPriceRepository repository;

    public PriceJpaAdapter(SpringDataPriceRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<ApplicablePrice> findApplicablePrice(LocalDateTime applicationDate, Long productId, Long brandId) {
        return repository.findTopByBrandIdAndProductIdAndStartDateLessThanEqualAndEndDateGreaterThanEqualOrderByPriorityDescStartDateDesc(brandId, productId,
                applicationDate, applicationDate).map(this::toDomain);
    }

    private ApplicablePrice toDomain(PriceEntity e) {
        return new ApplicablePrice(e.getProductId(), e.getBrandId(), e.getPriceList(), e.getStartDate(), e.getEndDate(), e.getPrice(), e.getCurrency());
    }
}