package com.prices.pricingservices.domain.exception;

import java.time.LocalDateTime;

public class PriceNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 6863336968940152420L;
    private final Long brandId;
    private final Long productId;
    private final LocalDateTime applicationDate;

    public PriceNotFoundException(Long brandId, Long productId, LocalDateTime applicationDate) {
        super("No applicable price for brandId=%d productId=%d at %s".formatted(brandId, productId, applicationDate));
        this.brandId = brandId;
        this.productId = productId;
        this.applicationDate = applicationDate;
    }

    public Long getBrandId() {
        return brandId;
    }

    public Long getProductId() {
        return productId;
    }

    public LocalDateTime getApplicationDate() {
        return applicationDate;
    }
}
