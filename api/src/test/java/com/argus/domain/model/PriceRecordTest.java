package com.argus.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PriceRecordTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    @Test
    void unRegistroExitosoGuardaElPrecio() {
        PriceRecord record = PriceRecord.success(1L, BigDecimal.TEN, NOW);

        assertThat(record.status()).isEqualTo(ScrapeStatus.OK);
        assertThat(record.price()).isEqualTo(BigDecimal.TEN);
    }

    @Test
    void unRegistroFallidoNoTienePrecio() {
        PriceRecord record = PriceRecord.failure(1L, ScrapeStatus.NETWORK_ERROR, NOW);

        assertThat(record.status()).isEqualTo(ScrapeStatus.NETWORK_ERROR);
        assertThat(record.price()).isNull();
    }

    @Test
    void rechazaUnRegistroExitosoSinPrecio() {
        assertThatThrownBy(() -> new PriceRecord(null, 1L, null, ScrapeStatus.OK, NOW))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("un PriceRecord OK requiere price");
    }

    @Test
    void rechazaUnRegistroFallidoConPrecio() {
        assertThatThrownBy(() -> new PriceRecord(null, 1L, BigDecimal.TEN, ScrapeStatus.PARSE_ERROR, NOW))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("un PriceRecord fallido no puede tener price");
    }

    @Test
    void failureRechazaElEstadoOk() {
        assertThatThrownBy(() -> PriceRecord.failure(1L, ScrapeStatus.OK, NOW))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("failure() no admite ScrapeStatus.OK");
    }

    @Test
    void rechazaUnRegistroSinProducto() {
        assertThatThrownBy(() -> PriceRecord.success(null, BigDecimal.TEN, NOW))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("productId no puede ser nulo");
    }

    @Test
    void rechazaUnRegistroSinEstado() {
        assertThatThrownBy(() -> new PriceRecord(null, 1L, null, null, NOW))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("status no puede ser nulo");
    }

    @Test
    void rechazaUnRegistroSinFechaDeConsulta() {
        assertThatThrownBy(() -> PriceRecord.success(1L, BigDecimal.TEN, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("scrapedAt no puede ser nulo");
    }
}
