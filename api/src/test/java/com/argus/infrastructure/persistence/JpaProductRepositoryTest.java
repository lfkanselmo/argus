package com.argus.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.argus.TestcontainersConfiguration;
import com.argus.domain.model.Product;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({
    TestcontainersConfiguration.class,
    JpaProductRepository.class,
    JpaPriceRecordRepository.class,
    JpaPriceAlertRepository.class
})
class JpaProductRepositoryTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    @Autowired
    private JpaProductRepository productRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void guardaYRecuperaUnProductoConTodosSusCampos() {
        Product saved = productRepository.save(Product.newTracking(
                "https://articulo.mercadolibre.cl/MLC-1",
                "Cámara 4K ñandú",
                new BigDecimal("399990.50"),
                "mercadolibre",
                NOW));
        flushAndClear();

        Optional<Product> found = productRepository.findById(saved.id());

        assertThat(found).hasValueSatisfying(product -> {
            assertThat(product.id()).isEqualTo(saved.id());
            assertThat(product.url()).isEqualTo("https://articulo.mercadolibre.cl/MLC-1");
            assertThat(product.name()).isEqualTo("Cámara 4K ñandú");
            assertThat(product.targetPrice()).isEqualByComparingTo("399990.50");
            assertThat(product.siteKey()).isEqualTo("mercadolibre");
            assertThat(product.active()).isTrue();
            assertThat(product.createdAt()).isEqualTo(NOW);
        });
    }

    @Test
    void guardaUnProductoSinNombreNiPrecioObjetivo() {
        Product saved = productRepository.save(
                Product.newTracking("https://articulo.mercadolibre.cl/MLC-2", null, null, "mercadolibre", NOW));
        flushAndClear();

        Optional<Product> found = productRepository.findById(saved.id());

        assertThat(found).hasValueSatisfying(product -> {
            assertThat(product.name()).isNull();
            assertThat(product.targetPrice()).isNull();
        });
    }

    @Test
    void guardarUnProductoExistenteActualizaSusDatos() {
        Product saved = productRepository.save(newProduct("https://articulo.mercadolibre.cl/MLC-3"));
        flushAndClear();

        productRepository.save(saved.paused());
        flushAndClear();

        assertThat(productRepository.findById(saved.id())).map(Product::active).contains(false);
    }

    @Test
    void findByIdDevuelveVacioSiElProductoNoExiste() {
        Optional<Product> found = productRepository.findById(Long.MAX_VALUE);

        assertThat(found).isEmpty();
    }

    @Test
    void findAllActiveExcluyeLosProductosPausados() {
        Product active = productRepository.save(newProduct("https://articulo.mercadolibre.cl/MLC-4"));
        Product paused = productRepository.save(
                newProduct("https://articulo.mercadolibre.cl/MLC-5").paused());
        flushAndClear();

        List<Product> found = productRepository.findAllActive();

        assertThat(found).extracting(Product::id).contains(active.id()).doesNotContain(paused.id());
    }

    @Test
    void findAllIncluyeActivosYPausados() {
        Product active = productRepository.save(newProduct("https://articulo.mercadolibre.cl/MLC-6"));
        Product paused = productRepository.save(
                newProduct("https://articulo.mercadolibre.cl/MLC-7").paused());
        flushAndClear();

        List<Product> found = productRepository.findAll();

        assertThat(found).extracting(Product::id).contains(active.id(), paused.id());
    }

    @Test
    void deleteByIdEliminaElProducto() {
        Product saved = productRepository.save(newProduct("https://articulo.mercadolibre.cl/MLC-8"));
        flushAndClear();

        productRepository.deleteById(saved.id());
        flushAndClear();

        assertThat(productRepository.findById(saved.id())).isEmpty();
    }

    private static Product newProduct(String url) {
        return Product.newTracking(url, "Producto", null, "mercadolibre", NOW);
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}
