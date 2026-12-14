package com.argus.infrastructure.scraper.bookstoscrapetest;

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
import com.argus.infrastructure.config.ScraperHttpConfig;
import com.argus.infrastructure.resilience.ResilientHttpClient;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;

import static org.assertj.core.api.Assertions.assertThat;

class BooksToScrapeTestScraperTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private HttpServer server;
    private BooksToScrapeTestScraper scraper;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/con-precio", exchange -> serveFixture(exchange, "producto-con-precio.html"));
        server.createContext("/sin-precio", exchange -> serveFixture(exchange, "sin-precio.html"));
        server.createContext("/redirige", exchange -> {
            exchange.getResponseHeaders().add("Location", "/con-precio");
            exchange.sendResponseHeaders(302, -1);
            exchange.close();
        });
        server.start();
        ResilientHttpClient httpClient = new ResilientHttpClient(
                CircuitBreakerRegistry.ofDefaults(),
                RetryRegistry.of(RetryConfig.custom().maxAttempts(1).build()),
                RateLimiterRegistry.ofDefaults());
        scraper = new BooksToScrapeTestScraper(
                new ScraperHttpConfig().scraperWebClient(WebClient.builder()),
                new BooksToScrapePriceExtractor(),
                httpClient,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void leeElPrecioYLoFechaConElReloj() {
        PriceRecord record = scraper.scrape(product(baseUrl() + "/con-precio"));

        assertThat(record.status()).isEqualTo(ScrapeStatus.OK);
        assertThat(record.price()).isEqualByComparingTo(new BigDecimal("51.77"));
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

    @Test
    void seIdentificaConSuClaveDeSitio() {
        assertThat(scraper.siteKey()).isEqualTo("books-to-scrape-test");
    }

    @Test
    void admiteUnaUrlDeSuSitio() {
        assertThat(scraper.supports("https://books.toscrape.com/catalogue/libro_1/index.html"))
                .isTrue();
    }

    @Test
    void rechazaUnaUrlDeOtroSitio() {
        assertThat(scraper.supports("https://articulo.mercadolibre.cl/MLC-1")).isFalse();
    }

    @Test
    void rechazaUnDominioQueSoloTerminaComoElSuyo() {
        assertThat(scraper.supports("https://eviltoscrape.com/catalogue/libro_1/index.html"))
                .isFalse();
    }

    @Test
    void rechazaUnaUrlSinHttps() {
        assertThat(scraper.supports("http://books.toscrape.com/catalogue/libro_1/index.html"))
                .isFalse();
    }

    @Test
    void noSigueRedireccionesYLasRegistraComoErrorDeRed() {
        PriceRecord record = scraper.scrape(product(baseUrl() + "/redirige"));

        assertThat(record.status()).isEqualTo(ScrapeStatus.NETWORK_ERROR);
    }

    @Test
    void rechazaUnaUrlSinHost() {
        assertThat(scraper.supports("sin-host")).isFalse();
    }

    @Test
    void rechazaUnaUrlMalFormada() {
        assertThat(scraper.supports("https://sitio con espacios.com/producto")).isFalse();
    }

    private String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    private static Product product(String url) {
        return new Product(1L, url, "Producto", null, "sitio", true, NOW);
    }

    private static void serveFixture(HttpExchange exchange, String fixture) throws IOException {
        try (InputStream body =
                BooksToScrapeTestScraperTest.class.getResourceAsStream("/fixtures/bookstoscrapetest/" + fixture)) {
            byte[] bytes = body.readAllBytes();
            exchange.getResponseHeaders().add("Content-Type", "text/html; charset=utf-8");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
        } finally {
            exchange.close();
        }
    }
}
