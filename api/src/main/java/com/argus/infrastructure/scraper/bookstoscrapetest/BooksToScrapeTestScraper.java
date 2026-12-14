package com.argus.infrastructure.scraper.bookstoscrapetest;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;
import com.argus.domain.port.PriceScraperPort;
import com.argus.infrastructure.resilience.ResilientHttpClient;
import com.argus.infrastructure.scraper.SiteUrlPolicy;

/**
 * Estrategia de prueba contra books.toscrape.com, un sitio publico construido
 * explicitamente para practicar scraping (sin proteccion anti-bot, robots.txt
 * permisivo). No trackea productos reales - existe para validar que sumar un
 * sitio nuevo es una clase mas, sin tocar el orquestador ni el resolver.
 */
@Component
public class BooksToScrapeTestScraper implements PriceScraperPort {

    private static final String SITE_KEY = "books-to-scrape-test";
    private static final List<String> SUPPORTED_DOMAINS = List.of("toscrape.com");
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private final WebClient webClient;
    private final BooksToScrapePriceExtractor priceExtractor;
    private final ResilientHttpClient resilientHttpClient;
    private final Clock clock;

    public BooksToScrapeTestScraper(
            WebClient scraperWebClient,
            BooksToScrapePriceExtractor priceExtractor,
            ResilientHttpClient resilientHttpClient,
            Clock clock) {
        this.webClient = scraperWebClient;
        this.priceExtractor = priceExtractor;
        this.resilientHttpClient = resilientHttpClient;
        this.clock = clock;
    }

    @Override
    public String siteKey() {
        return SITE_KEY;
    }

    @Override
    public boolean supports(String url) {
        return SiteUrlPolicy.isAllowed(url, SUPPORTED_DOMAINS);
    }

    @Override
    public PriceRecord scrape(Product product) {
        String html;
        try {
            html = resilientHttpClient.fetch(SITE_KEY, () -> downloadHtml(product.url()));
        } catch (Exception e) {
            return PriceRecord.failure(product.id(), ScrapeStatus.NETWORK_ERROR, Instant.now(clock));
        }

        Instant scrapedAt = Instant.now(clock);
        Document document = Jsoup.parse(html, product.url());
        return priceExtractor
                .extractPrice(document)
                .map(price -> PriceRecord.success(product.id(), price, scrapedAt))
                .orElseGet(() -> PriceRecord.failure(product.id(), ScrapeStatus.PARSE_ERROR, scrapedAt));
    }

    private String downloadHtml(String url) {
        return webClient
                .get()
                .uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(REQUEST_TIMEOUT)
                .block();
    }
}
