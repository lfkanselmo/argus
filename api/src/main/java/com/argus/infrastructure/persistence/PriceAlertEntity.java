package com.argus.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.argus.domain.model.AlertReason;
import com.argus.domain.model.PriceAlert;

@Entity
@Table(name = "price_alerts")
class PriceAlertEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AlertReason reason;

    @Column(name = "previous_price", precision = 12, scale = 2)
    private BigDecimal previousPrice;

    @Column(name = "new_price", precision = 12, scale = 2)
    private BigDecimal newPrice;

    @Column(name = "triggered_at", nullable = false)
    private Instant triggeredAt;

    protected PriceAlertEntity() {}

    private PriceAlertEntity(
            Long id,
            Long productId,
            AlertReason reason,
            BigDecimal previousPrice,
            BigDecimal newPrice,
            Instant triggeredAt) {
        this.id = id;
        this.productId = productId;
        this.reason = reason;
        this.previousPrice = previousPrice;
        this.newPrice = newPrice;
        this.triggeredAt = triggeredAt;
    }

    static PriceAlertEntity fromDomain(PriceAlert priceAlert) {
        return new PriceAlertEntity(
                priceAlert.id(),
                priceAlert.productId(),
                priceAlert.reason(),
                priceAlert.previousPrice(),
                priceAlert.newPrice(),
                priceAlert.triggeredAt());
    }

    PriceAlert toDomain() {
        return new PriceAlert(id, productId, reason, previousPrice, newPrice, triggeredAt);
    }
}
