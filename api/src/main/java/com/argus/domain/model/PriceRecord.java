package com.argus.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record PriceRecord(
        Long id,
        Long productId,
        BigDecimal price,
        ScrapeStatus status,
        Instant scrapedAt
) {

    public PriceRecord {
        Objects.requireNonNull(productId, "productId no puede ser nulo");
        Objects.requireNonNull(status, "status no puede ser nulo");
        Objects.requireNonNull(scrapedAt, "scrapedAt no puede ser nulo");
        if (status == ScrapeStatus.OK && price == null) {
            throw new IllegalArgumentException("un PriceRecord OK requiere price");
        }
        if (status != ScrapeStatus.OK && price != null) {
            throw new IllegalArgumentException("un PriceRecord fallido no puede tener price");
        }
    }

    public static PriceRecord success(Long productId, BigDecimal price) {
        return new PriceRecord(null, productId, price, ScrapeStatus.OK, Instant.now());
    }

    public static PriceRecord failure(Long productId, ScrapeStatus status) {
        if (status == ScrapeStatus.OK) {
            throw new IllegalArgumentException("failure() no admite ScrapeStatus.OK");
        }
        return new PriceRecord(null, productId, null, status, Instant.now());
    }
}
