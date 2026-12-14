package com.argus.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

public record Product(
        Long id, String url, String name, BigDecimal targetPrice, String siteKey, boolean active, Instant createdAt) {

    public Product {
        Objects.requireNonNull(url, "url no puede ser nulo");
        Objects.requireNonNull(siteKey, "siteKey no puede ser nulo");
        Objects.requireNonNull(createdAt, "createdAt no puede ser nulo");
        if (targetPrice != null && targetPrice.signum() <= 0) {
            throw new IllegalArgumentException("targetPrice debe ser positivo");
        }
    }

    public static Product newTracking(
            String url, String name, BigDecimal targetPrice, String siteKey, Instant createdAt) {
        return new Product(null, url, name, targetPrice, siteKey, true, createdAt);
    }

    public Product withTargetPrice(BigDecimal newTargetPrice) {
        return new Product(id, url, name, newTargetPrice, siteKey, active, createdAt);
    }

    public Product paused() {
        return new Product(id, url, name, targetPrice, siteKey, false, createdAt);
    }

    public Product resumed() {
        return new Product(id, url, name, targetPrice, siteKey, true, createdAt);
    }
}
