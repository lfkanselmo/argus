package com.argus.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.argus.domain.model.AlertReason;
import com.argus.domain.model.PriceAlert;

public record PriceAlertResponse(
        Long id,
        Long productId,
        AlertReason reason,
        BigDecimal previousPrice,
        BigDecimal newPrice,
        Instant triggeredAt) {

    public static PriceAlertResponse of(PriceAlert priceAlert) {
        return new PriceAlertResponse(
                priceAlert.id(),
                priceAlert.productId(),
                priceAlert.reason(),
                priceAlert.previousPrice(),
                priceAlert.newPrice(),
                priceAlert.triggeredAt());
    }
}
