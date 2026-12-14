package com.argus.application.dto;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.ScrapeStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PriceHistoryPointResponse(BigDecimal price, ScrapeStatus status, Instant scrapedAt) {

    public static PriceHistoryPointResponse of(PriceRecord priceRecord) {
        return new PriceHistoryPointResponse(priceRecord.price(), priceRecord.status(), priceRecord.scrapedAt());
    }
}
