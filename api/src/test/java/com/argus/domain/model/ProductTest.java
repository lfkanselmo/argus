package com.argus.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");
    private static final String URL = "https://articulo.mercadolibre.cl/MLC-1";

    private static final Product PRODUCT =
            new Product(1L, URL, "Producto", new BigDecimal("400000"), "mercadolibre", true, NOW);

    @Test
    void withTargetPriceCambiaSoloElPrecioObjetivo() {
        Product updated = PRODUCT.withTargetPrice(new BigDecimal("350000"));

        assertThat(updated)
                .isEqualTo(new Product(1L, URL, "Producto", new BigDecimal("350000"), "mercadolibre", true, NOW));
    }

    @Test
    void withTargetPriceAdmiteQuitarElPrecioObjetivo() {
        Product updated = PRODUCT.withTargetPrice(null);

        assertThat(updated.targetPrice()).isNull();
    }

    @Test
    void pausedDesactivaElProductoSinCambiarNadaMas() {
        Product paused = PRODUCT.paused();

        assertThat(paused)
                .isEqualTo(new Product(1L, URL, "Producto", new BigDecimal("400000"), "mercadolibre", false, NOW));
    }

    @Test
    void resumedReactivaElProductoSinCambiarNadaMas() {
        Product resumed = PRODUCT.paused().resumed();

        assertThat(resumed).isEqualTo(PRODUCT);
    }

    @Test
    void rechazaUnPrecioObjetivoCero() {
        assertThatThrownBy(() -> PRODUCT.withTargetPrice(BigDecimal.ZERO))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("targetPrice debe ser positivo");
    }

    @Test
    void rechazaUnPrecioObjetivoNegativo() {
        assertThatThrownBy(() -> PRODUCT.withTargetPrice(new BigDecimal("-1")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("targetPrice debe ser positivo");
    }

    @Test
    void rechazaUnProductoSinUrl() {
        assertThatThrownBy(() -> Product.newTracking(null, "Producto", null, "mercadolibre", NOW))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("url no puede ser nulo");
    }

    @Test
    void rechazaUnProductoSinSitio() {
        assertThatThrownBy(() -> Product.newTracking(URL, "Producto", null, null, NOW))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("siteKey no puede ser nulo");
    }

    @Test
    void rechazaUnProductoSinFechaDeAlta() {
        assertThatThrownBy(() -> Product.newTracking(URL, "Producto", null, "mercadolibre", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("createdAt no puede ser nulo");
    }
}
