package com.argus.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.argus.application.dto.UpdateProductRequest;
import com.argus.domain.exception.ProductNotFoundException;
import com.argus.domain.model.Product;
import com.argus.domain.port.PriceScraperPort;
import com.argus.domain.port.ProductRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProductCommandServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");
    private static final String URL = "https://books.toscrape.com/catalogue/libro_1/index.html";
    private static final Product PRODUCT =
            new Product(7L, URL, "Libro", new BigDecimal("20.00"), "books-to-scrape-test", true, NOW);

    private final ProductRepository productRepository = mock(ProductRepository.class);
    private final ScraperResolver scraperResolver = mock(ScraperResolver.class);
    private final ProductCommandService service =
            new ProductCommandService(productRepository, scraperResolver, Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void registraElProductoConLaHoraDelRelojYElSitioQueLoAdmite() {
        when(productRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        PriceScraperPort scraper = mock(PriceScraperPort.class);
        when(scraper.siteKey()).thenReturn("books-to-scrape-test");
        when(scraperResolver.resolve(URL)).thenReturn(scraper);

        Product product = service.track(URL, "Libro", new BigDecimal("20.00"));

        assertThat(product.createdAt()).isEqualTo(NOW);
        assertThat(product.siteKey()).isEqualTo("books-to-scrape-test");
        assertThat(product.active()).isTrue();
    }

    @Test
    void findAllDevuelveTodosLosProductosDelRepositorio() {
        when(productRepository.findAll()).thenReturn(List.of(PRODUCT));

        List<Product> products = service.findAll();

        assertThat(products).containsExactly(PRODUCT);
    }

    @Test
    void findByIdDevuelveElProductoExistente() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(PRODUCT));

        Product product = service.findById(7L);

        assertThat(product).isEqualTo(PRODUCT);
    }

    @Test
    void findByIdLanzaProductNotFoundSiNoExiste() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L)).isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void updateCambiaPrecioObjetivoYEstadoConUnSoloGuardado() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(PRODUCT));
        when(productRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        Product expected = PRODUCT.withTargetPrice(new BigDecimal("15.00")).paused();

        Product updated = service.update(7L, new UpdateProductRequest(new BigDecimal("15.00"), false));

        assertThat(updated).isEqualTo(expected);
        verify(productRepository).findById(7L);
        verify(productRepository).save(expected);
    }

    @Test
    void updateConSoloPrecioObjetivoConservaElEstado() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(PRODUCT));
        when(productRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Product updated = service.update(7L, new UpdateProductRequest(new BigDecimal("15.00"), null));

        assertThat(updated).isEqualTo(PRODUCT.withTargetPrice(new BigDecimal("15.00")));
        verify(productRepository).save(PRODUCT.withTargetPrice(new BigDecimal("15.00")));
    }

    @Test
    void updateConActiveTrueReactivaElProductoPausado() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(PRODUCT.paused()));
        when(productRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Product updated = service.update(7L, new UpdateProductRequest(null, true));

        assertThat(updated).isEqualTo(PRODUCT);
        verify(productRepository).save(PRODUCT);
    }

    @Test
    void updateSinCambiosNoGuardaNada() {
        when(productRepository.findById(7L)).thenReturn(Optional.of(PRODUCT));

        Product updated = service.update(7L, new UpdateProductRequest(null, true));

        assertThat(updated).isEqualTo(PRODUCT);
        verify(productRepository, never()).save(any());
    }

    @Test
    void updateDeUnProductoInexistenteNoGuardaNada() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, new UpdateProductRequest(BigDecimal.TEN, false)))
                .isInstanceOf(ProductNotFoundException.class);
        verify(productRepository, never()).save(any());
    }

    @Test
    void deleteBorraElProductoPorSuId() {
        service.delete(7L);

        verify(productRepository).deleteById(7L);
    }
}
