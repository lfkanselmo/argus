package com.argus.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.ScrapeStatus;

import static org.assertj.core.api.Assertions.assertThat;

class PriceHistoryPointResponseTest {

    private static final Instant SCRAPED_AT = Instant.parse("2026-01-02T06:00:00Z");

    @Test
    void copiaPrecioEstadoYFechaDeUnRegistroExitoso() {
        PriceRecord record = PriceRecord.success(1L, new BigDecimal("51.77"), SCRAPED_AT);

        PriceHistoryPointResponse point = PriceHistoryPointResponse.of(record);

        assertThat(point)
                .isEqualTo(new PriceHistoryPointResponse(new BigDecimal("51.77"), ScrapeStatus.OK, SCRAPED_AT));
    }

    @Test
    void conservaElEstadoDeFalloSinPrecio() {
        PriceRecord record = PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, SCRAPED_AT);

        PriceHistoryPointResponse point = PriceHistoryPointResponse.of(record);

        assertThat(point).isEqualTo(new PriceHistoryPointResponse(null, ScrapeStatus.PARSE_ERROR, SCRAPED_AT));
    }
}
