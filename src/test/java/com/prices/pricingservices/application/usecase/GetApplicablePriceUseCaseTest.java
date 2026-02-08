package com.prices.pricingservices.application.usecase;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.prices.pricingservices.domain.model.ApplicablePrice;
import com.prices.pricingservices.domain.port.out.PriceQueryPort;

class GetApplicablePriceUseCaseTest {

    @Test
    void returnsApplicablePrice() {
        PriceQueryPort port = (date, productId, brandId) -> Optional.of(new ApplicablePrice(35455L, 1L, 2L, LocalDateTime.of(2020, 6, 14, 15, 0),
                LocalDateTime.of(2020, 6, 14, 18, 30), new BigDecimal("25.45"), "EUR"));

        var uc = new GetApplicablePriceUseCase(port);

        var res = uc.getApplicablePrice(LocalDateTime.of(2020, 6, 14, 16, 0), 35455L, 1L);

        assertThat(res.priceList()).isEqualTo(2L);
        assertThat(res.finalPrice()).isEqualByComparingTo("25.45");
    }

    @Test
    void throwsWhenNotFound() {
        PriceQueryPort port = (date, productId, brandId) -> Optional.empty();
        var uc = new GetApplicablePriceUseCase(port);

        assertThatThrownBy(() -> uc.getApplicablePrice(LocalDateTime.now(), 35455L, 1L)).isInstanceOf(IllegalArgumentException.class);
    }
}