package com.argus.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record PriceAlert(
        Long id,
        Long productId,
        AlertReason reason,
        BigDecimal previousPrice,
        BigDecimal newPrice,
        Instant triggeredAt) {

    public PriceAlert {
        Objects.requireNonNull(productId, "productId no puede ser nulo");
        Objects.requireNonNull(reason, "reason no puede ser nulo");
        Objects.requireNonNull(triggeredAt, "triggeredAt no puede ser nulo");
        if (reason == AlertReason.PRICE_DROP) {
            Objects.requireNonNull(previousPrice, "una alerta de bajada de precio requiere previousPrice");
            Objects.requireNonNull(newPrice, "una alerta de bajada de precio requiere newPrice");
        }
    }

    public static PriceAlert priceDrop(
            Long productId, BigDecimal previousPrice, BigDecimal newPrice, Instant triggeredAt) {
        return new PriceAlert(null, productId, AlertReason.PRICE_DROP, previousPrice, newPrice, triggeredAt);
    }

    public static PriceAlert parseFailure(Long productId, Instant triggeredAt) {
        return new PriceAlert(null, productId, AlertReason.PARSE_FAILURE, null, null, triggeredAt);
    }
}
