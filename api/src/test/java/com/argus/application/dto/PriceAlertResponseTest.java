package com.argus.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.argus.domain.model.AlertReason;
import com.argus.domain.model.PriceAlert;

import static org.assertj.core.api.Assertions.assertThat;

class PriceAlertResponseTest {

    private static final Instant TRIGGERED_AT = Instant.parse("2026-01-02T06:00:00Z");

    @Test
    void copiaTodosLosDatosDeUnaAlertaDeBajadaDePrecio() {
        PriceAlert alert = new PriceAlert(
                5L, 1L, AlertReason.PRICE_DROP, new BigDecimal("500000"), new BigDecimal("400000"), TRIGGERED_AT);

        PriceAlertResponse response = PriceAlertResponse.of(alert);

        assertThat(response)
                .isEqualTo(new PriceAlertResponse(
                        5L,
                        1L,
                        AlertReason.PRICE_DROP,
                        new BigDecimal("500000"),
                        new BigDecimal("400000"),
                        TRIGGERED_AT));
    }

    @Test
    void dejaSinPreciosUnaAlertaDeFalloDeLectura() {
        PriceAlert alert = PriceAlert.parseFailure(1L, TRIGGERED_AT);

        PriceAlertResponse response = PriceAlertResponse.of(alert);

        assertThat(response.reason()).isEqualTo(AlertReason.PARSE_FAILURE);
        assertThat(response.previousPrice()).isNull();
        assertThat(response.newPrice()).isNull();
    }
}
