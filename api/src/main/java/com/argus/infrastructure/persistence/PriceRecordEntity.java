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

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.ScrapeStatus;

@Entity
@Table(name = "price_records")
class PriceRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(precision = 12, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScrapeStatus status;

    @Column(name = "scraped_at", nullable = false)
    private Instant scrapedAt;

    protected PriceRecordEntity() {}

    private PriceRecordEntity(Long id, Long productId, BigDecimal price, ScrapeStatus status, Instant scrapedAt) {
        this.id = id;
        this.productId = productId;
        this.price = price;
        this.status = status;
        this.scrapedAt = scrapedAt;
    }

    static PriceRecordEntity fromDomain(PriceRecord priceRecord) {
        return new PriceRecordEntity(
                priceRecord.id(),
                priceRecord.productId(),
                priceRecord.price(),
                priceRecord.status(),
                priceRecord.scrapedAt());
    }

    PriceRecord toDomain() {
        return new PriceRecord(id, productId, price, status, scrapedAt);
    }
}
