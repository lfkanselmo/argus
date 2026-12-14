package com.argus.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.argus.domain.model.Product;

@Entity
@Table(name = "products")
class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String url;

    private String name;

    @Column(name = "target_price", precision = 12, scale = 2)
    private BigDecimal targetPrice;

    @Column(name = "site_key", nullable = false)
    private String siteKey;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ProductEntity() {}

    private ProductEntity(
            Long id,
            String url,
            String name,
            BigDecimal targetPrice,
            String siteKey,
            boolean active,
            Instant createdAt) {
        this.id = id;
        this.url = url;
        this.name = name;
        this.targetPrice = targetPrice;
        this.siteKey = siteKey;
        this.active = active;
        this.createdAt = createdAt;
    }

    static ProductEntity fromDomain(Product product) {
        return new ProductEntity(
                product.id(),
                product.url(),
                product.name(),
                product.targetPrice(),
                product.siteKey(),
                product.active(),
                product.createdAt());
    }

    Product toDomain() {
        return new Product(id, url, name, targetPrice, siteKey, active, createdAt);
    }
}
