package com.argus.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.argus.TestcontainersConfiguration;
import com.argus.domain.model.AlertReason;
import com.argus.domain.model.PriceAlert;
import com.argus.domain.model.Product;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({
    TestcontainersConfiguration.class,
    JpaProductRepository.class,
    JpaPriceRecordRepository.class,
    JpaPriceAlertRepository.class
})
class JpaPriceAlertRepositoryTest {

    private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant T1 = Instant.parse("2026-01-01T06:00:00Z");
    private static final Instant T2 = Instant.parse("2026-01-01T12:00:00Z");

    @Autowired
    private JpaProductRepository productRepository;

    @Autowired
    private JpaPriceAlertRepository priceAlertRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Long productId;
    private Long otherProductId;

    @BeforeEach
    void setUp() {
        productId = saveProduct("https://articulo.mercadolibre.cl/MLC-20");
        otherProductId = saveProduct("https://articulo.mercadolibre.cl/MLC-21");
    }

    @Test
    void guardaYRecuperaUnaAlertaDeBajadaDePrecioConTodosSusCampos() {
        PriceAlert saved = priceAlertRepository.save(
                PriceAlert.priceDrop(productId, new BigDecimal("500000"), new BigDecimal("399990.99"), T1));
        flushAndClear();

        List<PriceAlert> found = priceAlertRepository.findByProductId(productId);

        assertThat(found).singleElement().satisfies(alert -> {
            assertThat(alert.id()).isEqualTo(saved.id());
            assertThat(alert.productId()).isEqualTo(productId);
            assertThat(alert.reason()).isEqualTo(AlertReason.PRICE_DROP);
            assertThat(alert.previousPrice()).isEqualByComparingTo("500000");
            assertThat(alert.newPrice()).isEqualByComparingTo("399990.99");
            assertThat(alert.triggeredAt()).isEqualTo(T1);
        });
    }

    @Test
    void guardaYRecuperaUnaAlertaDeFalloDeLecturaSinPrecios() {
        priceAlertRepository.save(PriceAlert.parseFailure(productId, T1));
        flushAndClear();

        List<PriceAlert> found = priceAlertRepository.findByProductId(productId);

        assertThat(found).singleElement().satisfies(alert -> {
            assertThat(alert.reason()).isEqualTo(AlertReason.PARSE_FAILURE);
            assertThat(alert.previousPrice()).isNull();
            assertThat(alert.newPrice()).isNull();
        });
    }

    @Test
    void findAllDevuelveLasAlertasDeTodosLosProductosDeLaMasRecienteALaMasAntigua() {
        priceAlertRepository.save(PriceAlert.parseFailure(productId, T0));
        priceAlertRepository.save(PriceAlert.parseFailure(otherProductId, T2));
        priceAlertRepository.save(PriceAlert.parseFailure(productId, T1));
        flushAndClear();

        List<PriceAlert> alerts = priceAlertRepository.findAll();

        assertThat(alerts).extracting(PriceAlert::triggeredAt).containsExactly(T2, T1, T0);
    }

    @Test
    void findByProductIdDevuelveSoloLasDelProductoDeLaMasRecienteALaMasAntigua() {
        priceAlertRepository.save(PriceAlert.parseFailure(productId, T0));
        priceAlertRepository.save(PriceAlert.parseFailure(otherProductId, T2));
        priceAlertRepository.save(PriceAlert.parseFailure(productId, T1));
        flushAndClear();

        List<PriceAlert> alerts = priceAlertRepository.findByProductId(productId);

        assertThat(alerts).extracting(PriceAlert::triggeredAt).containsExactly(T1, T0);
    }

    @Test
    void findByProductIdDevuelveVacioSiElProductoNoTieneAlertas() {
        List<PriceAlert> alerts = priceAlertRepository.findByProductId(productId);

        assertThat(alerts).isEmpty();
    }

    private Long saveProduct(String url) {
        return productRepository
                .save(Product.newTracking(url, "Producto", null, "mercadolibre", T0))
                .id();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
