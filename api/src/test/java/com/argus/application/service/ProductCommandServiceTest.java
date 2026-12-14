package com.argus.application.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import com.argus.domain.model.Product;
import com.argus.domain.port.PriceScraperPort;
import com.argus.domain.port.ProductRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductCommandServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");
    private static final String URL = "https://books.toscrape.com/catalogue/libro_1/index.html";

    @Test
    void registraElProductoConLaHoraDelRelojYElSitioQueLoAdmite() {
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        PriceScraperPort scraper = mock(PriceScraperPort.class);
        when(scraper.siteKey()).thenReturn("books-to-scrape-test");
        ScraperResolver scraperResolver = mock(ScraperResolver.class);
        when(scraperResolver.resolve(URL)).thenReturn(scraper);
        ProductCommandService service =
                new ProductCommandService(productRepository, scraperResolver, Clock.fixed(NOW, ZoneOffset.UTC));

        Product product = service.track(URL, "Libro", new BigDecimal("20.00"));

        assertThat(product.createdAt()).isEqualTo(NOW);
        assertThat(product.siteKey()).isEqualTo("books-to-scrape-test");
        assertThat(product.active()).isTrue();
    }
}
