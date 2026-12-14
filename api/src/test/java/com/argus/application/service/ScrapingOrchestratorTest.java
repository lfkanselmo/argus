package com.argus.application.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;
import com.argus.domain.port.PriceRecordRepository;
import com.argus.domain.port.PriceScraperPort;
import com.argus.domain.port.ProductRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScrapingOrchestratorTest {

    private static final long SCRAPE_MILLIS = 20;

    @Test
    void unFalloInesperadoEnUnProductoNoDetieneElRestoDelLote() {
        ProductRepository productRepository = mock(ProductRepository.class);
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        ScraperResolver scraperResolver = mock(ScraperResolver.class);
        AlertService alertService = mock(AlertService.class);
        PriceAnalyzer priceAnalyzer = new PriceAnalyzer(BigDecimal.valueOf(15));

        Product ok1 = product(1L);
        Product roto = product(2L);
        Product ok2 = product(3L);
        when(productRepository.findAllActive()).thenReturn(List.of(ok1, roto, ok2));
        when(priceRecordRepository.findLatestValidByProductId(anyLong())).thenReturn(Optional.empty());

        PriceScraperPort scraper = mock(PriceScraperPort.class);
        when(scraperResolver.resolve(anyString())).thenReturn(scraper);
        when(scraper.scrape(ok1)).thenReturn(PriceRecord.success(1L, BigDecimal.TEN));
        when(scraper.scrape(roto)).thenThrow(new RuntimeException("bug inesperado en el scraper"));
        when(scraper.scrape(ok2)).thenReturn(PriceRecord.success(3L, BigDecimal.TEN));

        ScrapingOrchestrator orchestrator = new ScrapingOrchestrator(
                productRepository, priceRecordRepository, scraperResolver, priceAnalyzer, alertService);

        orchestrator.runScrapingCycle();

        verify(priceRecordRepository).save(argThat(record -> record.productId().equals(1L)));
        verify(priceRecordRepository).save(argThat(record -> record.productId().equals(3L)));
        verify(priceRecordRepository, never())
                .save(argThat(record -> record.productId().equals(2L)));
    }

    @Test
    void avisaAlAlertServiceCuandoElAnalizadorDetectaUnaBajadaRelevante() {
        ProductRepository productRepository = mock(ProductRepository.class);
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        ScraperResolver scraperResolver = mock(ScraperResolver.class);
        AlertService alertService = mock(AlertService.class);
        PriceAnalyzer priceAnalyzer = new PriceAnalyzer(BigDecimal.valueOf(15));

        Product tracked = new Product(
                1L,
                "https://articulo.mercadolibre.cl/MLC-1",
                "Producto",
                new BigDecimal("400000"),
                "mercadolibre",
                true,
                Instant.now());
        when(productRepository.findAllActive()).thenReturn(List.of(tracked));
        when(priceRecordRepository.findLatestValidByProductId(1L)).thenReturn(Optional.empty());

        PriceScraperPort scraper = mock(PriceScraperPort.class);
        when(scraperResolver.resolve(anyString())).thenReturn(scraper);
        when(scraper.scrape(tracked)).thenReturn(PriceRecord.success(1L, new BigDecimal("350000")));

        ScrapingOrchestrator orchestrator = new ScrapingOrchestrator(
                productRepository, priceRecordRepository, scraperResolver, priceAnalyzer, alertService);

        orchestrator.runScrapingCycle();

        verify(alertService).raisePriceDrop(eq(tracked), any(), any(), any());
    }

    @Test
    void avisaAlAlertServiceDeUnPosibleFalloDeParseoSostenido() {
        ProductRepository productRepository = mock(ProductRepository.class);
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        ScraperResolver scraperResolver = mock(ScraperResolver.class);
        AlertService alertService = mock(AlertService.class);
        PriceAnalyzer priceAnalyzer = new PriceAnalyzer(BigDecimal.valueOf(15));

        Product tracked = product(1L);
        when(productRepository.findAllActive()).thenReturn(List.of(tracked));
        when(priceRecordRepository.findLatestValidByProductId(1L)).thenReturn(Optional.empty());

        PriceScraperPort scraper = mock(PriceScraperPort.class);
        when(scraperResolver.resolve(anyString())).thenReturn(scraper);
        when(scraper.scrape(tracked)).thenReturn(PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR));

        ScrapingOrchestrator orchestrator = new ScrapingOrchestrator(
                productRepository, priceRecordRepository, scraperResolver, priceAnalyzer, alertService);

        orchestrator.runScrapingCycle();

        verify(alertService).checkParseFailureStreak(tracked);
    }

    @Test
    void procesaEnParaleloLosProductosDeSitiosDistintos() {
        int totalSites = 50;
        List<Product> products = IntStream.rangeClosed(1, totalSites)
                .mapToObj(id -> product((long) id, "sitio-" + id))
                .toList();
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        ConcurrencyProbe probe = new ConcurrencyProbe();

        Instant start = Instant.now();
        orchestratorWithSlowScraper(products, priceRecordRepository, probe).runScrapingCycle();
        Duration elapsed = Duration.between(start, Instant.now());

        verify(priceRecordRepository, times(totalSites)).save(any());
        assertThat(probe.maxInFlight()).isGreaterThan(1);
        assertThat(elapsed).isLessThan(Duration.ofMillis(SCRAPE_MILLIS * totalSites));
    }

    @Test
    void procesaEnSerieLosProductosDeUnMismoSitio() {
        List<Product> products = IntStream.rangeClosed(1, 10)
                .mapToObj(id -> product((long) id, "mercadolibre"))
                .toList();
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        ConcurrencyProbe probe = new ConcurrencyProbe();

        orchestratorWithSlowScraper(products, priceRecordRepository, probe).runScrapingCycle();

        verify(priceRecordRepository, times(products.size())).save(any());
        assertThat(probe.maxInFlight()).isEqualTo(1);
    }

    private static ScrapingOrchestrator orchestratorWithSlowScraper(
            List<Product> products, PriceRecordRepository priceRecordRepository, ConcurrencyProbe probe) {
        ProductRepository productRepository = mock(ProductRepository.class);
        when(productRepository.findAllActive()).thenReturn(products);
        when(priceRecordRepository.findLatestValidByProductId(anyLong())).thenReturn(Optional.empty());
        PriceScraperPort scraper = mock(PriceScraperPort.class);
        when(scraper.scrape(any())).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            probe.run(() -> Thread.sleep(SCRAPE_MILLIS));
            return PriceRecord.success(product.id(), BigDecimal.TEN);
        });
        ScraperResolver scraperResolver = mock(ScraperResolver.class);
        when(scraperResolver.resolve(anyString())).thenReturn(scraper);
        return new ScrapingOrchestrator(
                productRepository,
                priceRecordRepository,
                scraperResolver,
                new PriceAnalyzer(BigDecimal.valueOf(15)),
                mock(AlertService.class));
    }

    private static final class ConcurrencyProbe {

        private final AtomicInteger inFlight = new AtomicInteger();
        private final AtomicInteger maxInFlight = new AtomicInteger();

        void run(Work work) throws InterruptedException {
            maxInFlight.accumulateAndGet(inFlight.incrementAndGet(), Math::max);
            try {
                work.run();
            } finally {
                inFlight.decrementAndGet();
            }
        }

        int maxInFlight() {
            return maxInFlight.get();
        }
    }

    @FunctionalInterface
    private interface Work {
        void run() throws InterruptedException;
    }

    private Product product(Long id) {
        return product(id, "mercadolibre");
    }

    private static Product product(Long id, String siteKey) {
        return new Product(
                id, "https://articulo.mercadolibre.cl/MLC-" + id, "Producto " + id, null, siteKey, true, Instant.now());
    }
}
