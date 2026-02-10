package com.prices.pricingservices.adapters.out.persistence.jpa;


import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.prices.pricingservices.adapters.out.PriceJpaAdapter;
import com.prices.pricingservices.domain.port.out.PriceQueryPort;

@DataJpaTest
@Import(PriceJpaAdapter.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
class PriceJpaAdapterDataJpaTest {

    @Autowired
    PriceQueryPort port;

    @Test
    void shouldReturnPriorityPriceWhenOverlaps() {
        var res = port.findCandidates(LocalDateTime.of(2020, 6, 14, 16, 0), 35455L, 1L);

        assertThat(res).isNotEmpty();
        assertThat(res.get(0).priceList()).isEqualTo(1L);
        assertThat(res.get(0).price()).isEqualByComparingTo("35.50");
    }
}