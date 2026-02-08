package com.prices.pricingservices.adapters.in.web;


import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.prices.pricingservices.adapters.in.web.dto.PriceApplyResponse;
import com.prices.pricingservices.application.port.in.GetApplicablePriceQuery;
import com.prices.pricingservices.domain.model.ApplicablePrice;

import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/prices")
@Validated
public class PriceController {

    private final GetApplicablePriceQuery getApplicablePriceQuery;

    public PriceController(GetApplicablePriceQuery getApplicablePriceQuery) {
        this.getApplicablePriceQuery = getApplicablePriceQuery;
    }

    @GetMapping("/apply")
    public PriceApplyResponse apply(@RequestParam @NotNull @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime applicationDate,
            @RequestParam @NotNull Long productId, @RequestParam @NotNull Long brandId) {
        ApplicablePrice p = getApplicablePriceQuery.getApplicablePrice(applicationDate, productId, brandId);
        return new PriceApplyResponse(p.productId(), p.brandId(), p.priceList(), p.startDate(), p.endDate(), p.finalPrice(), p.currency());
    }
}
