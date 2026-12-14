package com.argus.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.argus.domain.model.PriceAlert;
import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;

@Component
public class PriceAnalyzer {

    private final BigDecimal dropThresholdPercent;

    public PriceAnalyzer(@Value("${argus.scraping.price-drop-threshold-percent}") BigDecimal dropThresholdPercent) {
        this.dropThresholdPercent = dropThresholdPercent;
    }

    public Optional<PriceAlert> analyze(Product product, Optional<PriceRecord> previous, PriceRecord current) {
        if (current.status() != ScrapeStatus.OK) {
            return Optional.empty();
        }

        boolean crossedTarget = crossedTarget(product, previous, current);
        boolean suddenDrop = previous.map(record -> isSuddenDrop(record.price(), current.price()))
                .orElse(false);

        if (!crossedTarget && !suddenDrop) {
            return Optional.empty();
        }

        BigDecimal previousPrice = previous.map(PriceRecord::price).orElse(current.price());
        return Optional.of(PriceAlert.priceDrop(product.id(), previousPrice, current.price(), current.scrapedAt()));
    }

    private boolean crossedTarget(Product product, Optional<PriceRecord> previous, PriceRecord current) {
        boolean wasAboveTarget = previous.map(record -> !isAtOrBelowTarget(product, record.price()))
                .orElse(true);
        return wasAboveTarget && isAtOrBelowTarget(product, current.price());
    }

    private boolean isAtOrBelowTarget(Product product, BigDecimal price) {
        return product.targetPrice() != null && price.compareTo(product.targetPrice()) <= 0;
    }

    private boolean isSuddenDrop(BigDecimal previousPrice, BigDecimal currentPrice) {
        if (previousPrice.signum() <= 0) {
            return false;
        }
        BigDecimal dropPercent = previousPrice
                .subtract(currentPrice)
                .divide(previousPrice, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        return dropPercent.compareTo(dropThresholdPercent) >= 0;
    }
}
