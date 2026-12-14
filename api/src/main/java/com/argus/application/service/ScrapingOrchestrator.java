package com.argus.application.service;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;
import com.argus.domain.port.PriceRecordRepository;
import com.argus.domain.port.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.Executors;

@Component
public class ScrapingOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(ScrapingOrchestrator.class);

    private final ProductRepository productRepository;
    private final PriceRecordRepository priceRecordRepository;
    private final ScraperResolver scraperResolver;
    private final PriceAnalyzer priceAnalyzer;
    private final AlertService alertService;

    public ScrapingOrchestrator(ProductRepository productRepository,
                                 PriceRecordRepository priceRecordRepository,
                                 ScraperResolver scraperResolver,
                                 PriceAnalyzer priceAnalyzer,
                                 AlertService alertService) {
        this.productRepository = productRepository;
        this.priceRecordRepository = priceRecordRepository;
        this.scraperResolver = scraperResolver;
        this.priceAnalyzer = priceAnalyzer;
        this.alertService = alertService;
    }

    public void runScrapingCycle() {
        var activeProducts = productRepository.findAllActive();
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            activeProducts.forEach(product -> executor.submit(() -> processSafely(product)));
        }
    }

    private void processSafely(Product product) {
        try {
            process(product);
        } catch (Exception e) {
            log.error("Fallo inesperado procesando el producto {}: {}", product.id(), e.getMessage(), e);
        }
    }

    private void process(Product product) {
        Optional<PriceRecord> previous = priceRecordRepository.findLatestValidByProductId(product.id());

        PriceRecord current = scraperResolver.resolve(product.url()).scrape(product);
        priceRecordRepository.save(current);

        if (current.status() == ScrapeStatus.PARSE_ERROR) {
            alertService.checkParseFailureStreak(product);
        }

        priceAnalyzer.analyze(product, previous, current)
                .ifPresent(alert -> alertService.raisePriceDrop(product, alert, previous.orElse(current), current));
    }
}
