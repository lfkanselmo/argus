package com.argus.application.dto;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;

import static org.assertj.core.api.Assertions.assertThat;

class ProductResponseTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-01T12:00:00Z");
    private static final Instant SCRAPED_AT = Instant.parse("2026-01-02T06:00:00Z");
    private static final Product PRODUCT = new Product(
            3L,
            "https://articulo.mercadolibre.cl/MLC-3",
            "Producto",
            new BigDecimal("400000"),
            "mercadolibre",
            true,
            CREATED_AT);

    @Test
    void copiaLosDatosDelProductoYElUltimoPrecioValido() {
        PriceRecord latestValid = PriceRecord.success(3L, new BigDecimal("399990"), SCRAPED_AT);

        ProductResponse response = ProductResponse.of(PRODUCT, latestValid);

        assertThat(response)
                .isEqualTo(new ProductResponse(
                        3L,
                        "https://articulo.mercadolibre.cl/MLC-3",
                        "Producto",
                        new BigDecimal("400000"),
                        "mercadolibre",
                        true,
                        CREATED_AT,
                        new BigDecimal("399990"),
                        SCRAPED_AT));
    }

    @Test
    void dejaSinUltimoPrecioNiFechaSiNoHayRegistroValido() {
        ProductResponse response = ProductResponse.of(PRODUCT, null);

        assertThat(response.lastPrice()).isNull();
        assertThat(response.lastCheckedAt()).isNull();
    }
}
