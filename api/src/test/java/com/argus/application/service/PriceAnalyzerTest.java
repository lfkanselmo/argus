package com.argus.application.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.argus.domain.model.PriceAlert;
import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;

import static org.assertj.core.api.Assertions.assertThat;

class PriceAnalyzerTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private final PriceAnalyzer analyzer = new PriceAnalyzer(BigDecimal.valueOf(15));

    @Test
    void alertaSiElPrecioActualBajaDelObjetivo() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("399000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.empty(), current);

        assertThat(alert).isPresent();
    }

    @Test
    void alertaAlCruzarElObjetivoDesdeArriba() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("410000"), NOW);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("399000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isPresent();
    }

    @Test
    void sinAlertaSiElPrecioYaEstabaBajoElObjetivo() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("399000"), NOW);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("398000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void alertaPorCaidaBruscaAunqueYaEstuvieraBajoElObjetivo() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("300000"), NOW);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("200000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isPresent();
    }

    @Test
    void alertaSiElPrecioLlegaJustoAlObjetivoDesdeArriba() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("410000"), NOW);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("400000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isPresent();
    }

    @Test
    void sinAlertaSiElPrecioAnteriorYaEraIgualAlObjetivo() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("400000"), NOW);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("399000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void sinAlertaAlSubirElObjetivoPorEncimaDelPrecioQueYaHabia() {
        Product product = productWithTarget(new BigDecimal("450000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("400000"), NOW);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("400000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void fechaLaAlertaConLaConsultaQueLaProvoca() {
        Product product = productWithTarget(null);
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("100000"), NOW);
        Instant consultaActual = NOW.plusSeconds(60);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("80000"), consultaActual);

        Optional<PriceAlert> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).map(PriceAlert::triggeredAt).contains(consultaActual);
    }

    @Test
    void sinAlertaSiElPrecioSigueSobreElObjetivoYNoHayCaidaBrusca() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("500000"), NOW);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("490000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void alertaSiLaCaidaRespectoAlAnteriorSuperaElUmbral() {
        Product product = productWithTarget(null);
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("100000"), NOW);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("80000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isPresent();
    }

    @Test
    void sinAlertaSiLaCaidaEstaPorDebajoDelUmbral() {
        Product product = productWithTarget(null);
        PriceRecord previous = PriceRecord.success(product.id(), new BigDecimal("100000"), NOW);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("90000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void sinAlertaSiElRegistroActualNoEsExitoso() {
        Product product = productWithTarget(new BigDecimal("400000"));
        PriceRecord current = PriceRecord.failure(product.id(), ScrapeStatus.PARSE_ERROR, NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.empty(), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void sinAlertaSinPrecioObjetivoNiRegistroAnterior() {
        Product product = productWithTarget(null);
        PriceRecord current = PriceRecord.success(product.id(), new BigDecimal("100000"), NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.empty(), current);

        assertThat(alert).isEmpty();
    }

    @Test
    void sinAlertaPorCaidaBruscaSiElPrecioAnteriorEraCero() {
        Product product = productWithTarget(null);
        PriceRecord previous = PriceRecord.success(product.id(), BigDecimal.ZERO, NOW);
        PriceRecord current = PriceRecord.success(product.id(), BigDecimal.ZERO, NOW);

        Optional<?> alert = analyzer.analyze(product, Optional.of(previous), current);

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
                NOW);
    }
}
