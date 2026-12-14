package com.argus.application.dto;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String url,
        String name,
        BigDecimal targetPrice,
        String siteKey,
        boolean active,
        Instant createdAt,
        BigDecimal lastPrice,
        Instant lastCheckedAt
) {

    public static ProductResponse of(Product product, PriceRecord latestValid) {
        BigDecimal lastPrice = latestValid == null ? null : latestValid.price();
        Instant lastCheckedAt = latestValid == null ? null : latestValid.scrapedAt();
        return new ProductResponse(product.id(), product.url(), product.name(), product.targetPrice(),
                product.siteKey(), product.active(), product.createdAt(), lastPrice, lastCheckedAt);
    }
}
