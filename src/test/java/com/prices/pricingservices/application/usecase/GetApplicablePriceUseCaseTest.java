package com.prices.pricingservices.application.usecase;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.prices.pricingservices.domain.exception.PriceNotFoundException;
import com.prices.pricingservices.domain.model.ApplicablePrice;
import com.prices.pricingservices.domain.model.PriceCandidate;
import com.prices.pricingservices.domain.port.out.PriceQueryPort;

class GetApplicablePriceUseCaseTest {

    @Test
    void returnsApplicablePrice_withHighestPriority_whenMultipleCandidates() {

        PriceQueryPort port = (date, productId, brandId) -> List.of(
                new PriceCandidate(35455L, 1L, 1L, LocalDateTime.of(2020, 6, 14, 0, 0), LocalDateTime.of(2020, 12, 31, 23, 59, 59), 0, new BigDecimal("35.50"),
                        "EUR"),
                new PriceCandidate(35455L, 1L, 2L, LocalDateTime.of(2020, 6, 14, 15, 0), LocalDateTime.of(2020, 6, 14, 18, 30), 1, new BigDecimal("25.45"),
                        "EUR"));

        var uc = new GetApplicablePriceUseCase(port);

        ApplicablePrice res = uc.getApplicablePrice(LocalDateTime.of(2020, 6, 14, 16, 0), 35455L, 1L);

        assertThat(res.priceList()).isEqualTo(2L);
        assertThat(res.finalPrice()).isEqualByComparingTo("25.45");
    }

    @Test
    void throwsBusinessException_whenNoCandidatesFound() {

        PriceQueryPort port = (date, productId, brandId) -> List.of();
        var uc = new GetApplicablePriceUseCase(port);

        assertThatThrownBy(() -> uc.getApplicablePrice(LocalDateTime.now(), 35455L, 1L)).isInstanceOf(PriceNotFoundException.class);
    }

    @Test
    void returnsLatestStartDate_whenSamePriority() {

        PriceQueryPort port = (date, productId, brandId) -> List.of(
                new PriceCandidate(35455L, 1L, 1L, LocalDateTime.of(2020, 6, 14, 0, 0), LocalDateTime.of(2020, 12, 31, 23, 59, 59), 1, new BigDecimal("40.00"),
                        "EUR"),
                new PriceCandidate(35455L, 1L, 2L, LocalDateTime.of(2020, 6, 14, 15, 0), LocalDateTime.of(2020, 6, 14, 18, 30), 1, new BigDecimal("25.45"),
                        "EUR"));

        var uc = new GetApplicablePriceUseCase(port);

        var res = uc.getApplicablePrice(LocalDateTime.of(2020, 6, 14, 16, 0), 35455L, 1L);

        assertThat(res.priceList()).isEqualTo(2L);
    }

}
