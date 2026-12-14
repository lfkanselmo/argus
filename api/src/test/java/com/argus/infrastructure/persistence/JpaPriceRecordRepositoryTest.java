package com.argus.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.argus.TestcontainersConfiguration;
import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({
    TestcontainersConfiguration.class,
    JpaProductRepository.class,
    JpaPriceRecordRepository.class,
    JpaPriceAlertRepository.class
})
class JpaPriceRecordRepositoryTest {

    private static final Instant T0 = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant T1 = Instant.parse("2026-01-01T06:00:00Z");
    private static final Instant T2 = Instant.parse("2026-01-01T12:00:00Z");
    private static final Instant T3 = Instant.parse("2026-01-01T18:00:00Z");

    @Autowired
    private JpaProductRepository productRepository;

    @Autowired
    private JpaPriceRecordRepository priceRecordRepository;

    @Autowired
    private TestEntityManager entityManager;

    private Long productId;
    private Long otherProductId;

    @BeforeEach
    void setUp() {
        productId = saveProduct("https://articulo.mercadolibre.cl/MLC-10");
        otherProductId = saveProduct("https://articulo.mercadolibre.cl/MLC-11");
    }

    @Test
    void guardaYRecuperaUnRegistroExitosoConTodosSusCampos() {
        PriceRecord saved = priceRecordRepository.save(PriceRecord.success(productId, new BigDecimal("459.99"), T1));
        flushAndClear();

        List<PriceRecord> found = priceRecordRepository.findRecentByProductId(productId, 1);

        assertThat(found).singleElement().satisfies(record -> {
            assertThat(record.id()).isEqualTo(saved.id());
            assertThat(record.productId()).isEqualTo(productId);
            assertThat(record.price()).isEqualByComparingTo("459.99");
            assertThat(record.status()).isEqualTo(ScrapeStatus.OK);
            assertThat(record.scrapedAt()).isEqualTo(T1);
        });
    }

    @Test
    void guardaYRecuperaUnRegistroFallidoSinPrecio() {
        priceRecordRepository.save(PriceRecord.failure(productId, ScrapeStatus.NETWORK_ERROR, T1));
        flushAndClear();

        List<PriceRecord> found = priceRecordRepository.findRecentByProductId(productId, 1);

        assertThat(found).singleElement().satisfies(record -> {
            assertThat(record.price()).isNull();
            assertThat(record.status()).isEqualTo(ScrapeStatus.NETWORK_ERROR);
        });
    }

    @Test
    void findLatestValidDevuelveElExitoMasRecienteIgnorandoLosFallos() {
        priceRecordRepository.save(PriceRecord.success(productId, new BigDecimal("100"), T0));
        priceRecordRepository.save(PriceRecord.success(productId, new BigDecimal("90"), T1));
        priceRecordRepository.save(PriceRecord.failure(productId, ScrapeStatus.PARSE_ERROR, T2));
        priceRecordRepository.save(PriceRecord.success(otherProductId, new BigDecimal("10"), T3));
        flushAndClear();

        Optional<PriceRecord> latest = priceRecordRepository.findLatestValidByProductId(productId);

        assertThat(latest).hasValueSatisfying(record -> {
            assertThat(record.scrapedAt()).isEqualTo(T1);
            assertThat(record.price()).isEqualByComparingTo("90");
        });
    }

    @Test
    void findLatestValidDevuelveVacioSiSoloHayFallos() {
        priceRecordRepository.save(PriceRecord.failure(productId, ScrapeStatus.PARSE_ERROR, T0));
        flushAndClear();

        Optional<PriceRecord> latest = priceRecordRepository.findLatestValidByProductId(productId);

        assertThat(latest).isEmpty();
    }

    @Test
    void findRecentDevuelveLosMasRecientesPrimeroHastaElLimite() {
        priceRecordRepository.save(PriceRecord.success(productId, BigDecimal.TEN, T0));
        priceRecordRepository.save(PriceRecord.failure(productId, ScrapeStatus.PARSE_ERROR, T1));
        priceRecordRepository.save(PriceRecord.success(productId, BigDecimal.TEN, T2));
        priceRecordRepository.save(PriceRecord.success(otherProductId, BigDecimal.TEN, T3));
        flushAndClear();

        List<PriceRecord> recent = priceRecordRepository.findRecentByProductId(productId, 2);

        assertThat(recent).extracting(PriceRecord::scrapedAt).containsExactly(T2, T1);
    }

    @Test
    void findHistoryDevuelveLosRegistrosDelIntervaloInclusivoEnOrdenCronologico() {
        priceRecordRepository.save(PriceRecord.success(productId, BigDecimal.TEN, T3));
        priceRecordRepository.save(PriceRecord.success(productId, BigDecimal.TEN, T0));
        priceRecordRepository.save(PriceRecord.failure(productId, ScrapeStatus.PARSE_ERROR, T2));
        priceRecordRepository.save(PriceRecord.success(productId, BigDecimal.TEN, T1));
        priceRecordRepository.save(PriceRecord.success(otherProductId, BigDecimal.TEN, T1));
        flushAndClear();

        List<PriceRecord> history = priceRecordRepository.findHistoryByProductId(productId, T1, T2);

        assertThat(history).extracting(PriceRecord::scrapedAt).containsExactly(T1, T2);
    }

    @Test
    void findHistoryDevuelveVacioSiNoHayRegistrosEnElIntervalo() {
        priceRecordRepository.save(PriceRecord.success(productId, BigDecimal.TEN, T0));
        flushAndClear();

        List<PriceRecord> history = priceRecordRepository.findHistoryByProductId(productId, T1, T3);

        assertThat(history).isEmpty();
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
