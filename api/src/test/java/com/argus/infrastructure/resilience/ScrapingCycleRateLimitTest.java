package com.argus.infrastructure.resilience;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.LongStream;

import org.junit.jupiter.api.Test;

import com.argus.application.service.AlertService;
import com.argus.application.service.PriceAnalyzer;
import com.argus.application.service.ScraperResolver;
import com.argus.application.service.ScrapingOrchestrator;
import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;
import com.argus.domain.port.PriceRecordRepository;
import com.argus.domain.port.PriceScraperPort;
import com.argus.domain.port.ProductRepository;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScrapingCycleRateLimitTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private static final String SITE = "tienda";
    private static final int PRODUCTS = 20;

    @Test
    void ningunProductoDeUnSitioSeQuedaSinTurnoEnSuLimitador() {
        ResilientHttpClient httpClient = new ResilientHttpClient(
                CircuitBreakerRegistry.ofDefaults(),
                RetryRegistry.of(RetryConfig.custom().maxAttempts(1).build()),
                RateLimiterRegistry.of(RateLimiterConfig.custom()
                        .limitForPeriod(1)
                        .limitRefreshPeriod(Duration.ofMillis(20))
                        .timeoutDuration(Duration.ofMillis(100))
                        .build()));
        PriceScraperPort scraperQuePasaPorElLimitador = mock(PriceScraperPort.class);
        when(scraperQuePasaPorElLimitador.scrape(any())).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            try {
                httpClient.fetch(SITE, () -> "html");
                return PriceRecord.success(product.id(), BigDecimal.TEN, NOW);
            } catch (RuntimeException e) {
                return PriceRecord.failure(product.id(), ScrapeStatus.NETWORK_ERROR, NOW);
            }
        });
        ScraperResolver scraperResolver = mock(ScraperResolver.class);
        when(scraperResolver.resolve(anyString())).thenReturn(scraperQuePasaPorElLimitador);
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.findAllActive()).thenReturn(products());
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        when(priceRecordRepository.findLatestValidByProductId(anyLong())).thenReturn(Optional.empty());
        ScrapingOrchestrator orchestrator = new ScrapingOrchestrator(
                productRepository,
                priceRecordRepository,
                scraperResolver,
                new PriceAnalyzer(BigDecimal.valueOf(15)),
                mock(AlertService.class));

        orchestrator.runScrapingCycle();

        verify(priceRecordRepository, never()).save(argThat(record -> record.status() != ScrapeStatus.OK));
    }

    private static List<Product> products() {
        return LongStream.rangeClosed(1, PRODUCTS)
                .mapToObj(id ->
                        new Product(id, "https://tienda.test/" + id, "Producto " + id, null, SITE, true, Instant.EPOCH))
                .toList();
    }
}
