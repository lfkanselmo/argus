package com.argus.infrastructure.scraper.mercadolibre;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;
import com.argus.infrastructure.resilience.ResilientHttpClient;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;

import static org.assertj.core.api.Assertions.assertThat;

class JsoupMercadoLibreScraperTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private HttpServer server;
    private JsoupMercadoLibreScraper scraper;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/con-precio", exchange -> serveFixture(exchange, "precio-meta.html"));
        server.createContext("/sin-precio", exchange -> serveFixture(exchange, "sin-precio.html"));
        server.start();
        ResilientHttpClient httpClient = new ResilientHttpClient(
                CircuitBreakerRegistry.ofDefaults(),
                RetryRegistry.of(RetryConfig.custom().maxAttempts(1).build()),
                RateLimiterRegistry.ofDefaults());
        scraper = new JsoupMercadoLibreScraper(
                WebClient.builder(), new MercadoLibrePriceExtractor(), httpClient, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void leeElPrecioYLoFechaConElReloj() {
        PriceRecord record = scraper.scrape(product(baseUrl() + "/con-precio"));

        assertThat(record.status()).isEqualTo(ScrapeStatus.OK);
        assertThat(record.price()).isEqualByComparingTo(new BigDecimal("459990"));
        assertThat(record.scrapedAt()).isEqualTo(NOW);
    }

    @Test
    void registraUnErrorDeLecturaSiLaPaginaNoTienePrecio() {
        PriceRecord record = scraper.scrape(product(baseUrl() + "/sin-precio"));

        assertThat(record.status()).isEqualTo(ScrapeStatus.PARSE_ERROR);
        assertThat(record.scrapedAt()).isEqualTo(NOW);
    }

    @Test
    void registraUnErrorDeRedSiElSitioNoResponde() {
        String url = baseUrl() + "/con-precio";
        server.stop(0);

        PriceRecord record = scraper.scrape(product(url));

        assertThat(record.status()).isEqualTo(ScrapeStatus.NETWORK_ERROR);
        assertThat(record.scrapedAt()).isEqualTo(NOW);
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    private static Product product(String url) {
        return new Product(1L, url, "Producto", null, "sitio", true, NOW);
    }

    private static void serveFixture(HttpExchange exchange, String fixture) throws IOException {
        try (InputStream body =
                JsoupMercadoLibreScraperTest.class.getResourceAsStream("/fixtures/mercadolibre/" + fixture)) {
            byte[] bytes = body.readAllBytes();
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
        } finally {
            exchange.close();
        }
    }
}
