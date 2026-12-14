package com.argus.application.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;

import static org.assertj.core.api.Assertions.assertThat;

class PriceAnalyzerTest {

    private final PriceAnalyzer analyzer = new PriceAnalyzer(BigDecimal.valueOf(15));

    @Test
    void alertaSiElPrecioActualBajaDelObjetivo() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("399000"));

        Optional<?> alert = analyzer.analyze(product, Optional.empty(), current);

        assertThat(alert).isPresent();
    }

    @Test
    void alertaAlCruzarElObjetivoDesdeArriba() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("410000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("399000"));

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isPresent();
    }

    @Test
    void sinAlertaSiElPrecioYaEstabaBajoElObjetivo() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("399000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("398000"));

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void alertaPorCaidaBruscaAunqueYaEstuvieraBajoElObjetivo() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("300000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("200000"));

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isPresent();
    }

    @Test
    void alertaSiElPrecioLlegaJustoAlObjetivoDesdeArriba() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("410000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("400000"));

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isPresent();
    }

    @Test
    void sinAlertaSiElPrecioAnteriorYaEraIgualAlObjetivo() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("400000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("399000"));

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void sinAlertaAlSubirElObjetivoPorEncimaDelPrecioQueYaHabia() {
        Product product = productWithTarget(new BigDecimal("450000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("400000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("400000"));

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void sinAlertaSiElPrecioSigueSobreElObjetivoYNoHayCaidaBrusca() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("500000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("490000"));

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void alertaSiLaCaidaRespectoAlAnteriorSuperaElUmbral() {
        Product product = productWithTarget(null);
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("100000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("80000"));

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isPresent();
    }

    @Test
    void sinAlertaSiLaCaidaEstaPorDebajoDelUmbral() {
        Product product = productWithTarget(null);
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("100000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("90000"));

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void sinAlertaSiElRegistroActualNoEsExitoso() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord current = PriceRecord.failure(product.id(), ScrapeStatus.PARSE_ERROR);

        Optional<?> alert = analyzer.analyze(product, Optional.empty(), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void sinAlertaSinPrecioObjetivoNiRegistroAnterior() {
        Product product = productWithTarget(null);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("100000"));

        Optional<?> alert = analyzer.analyze(product, Optional.empty(), current);

        assertThat(alert).isEmpty();
    }

    private Product productWithTarget(BigDecimal targetPrice) {
        return new Product(
                1L,
                "https://articulo.mercadolibre.cl/MLC-1",
                "Producto de prueba",
                targetPrice,
                "mercadolibre",
                true,
                Instant.now());
    }
}
