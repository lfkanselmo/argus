package com.argus.infrastructure.scraper.bookstoscrapetest;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BooksToScrapePriceExtractorTest {

    private final BooksToScrapePriceExtractor extractor = new BooksToScrapePriceExtractor();

    @Test
    void extraeElPrecioDelTextoVisible() {
        assertThat(extractor.extractPrice(loadFixture("producto-con-precio.html")))
                .contains(new BigDecimal("51.77"));
    }

    @Test
    void devuelveVacioSiNoHayPrecio() {
        assertThat(extractor.extractPrice(loadFixture("sin-precio.html"))).isEmpty();
    }

    private Document loadFixture(String fileName) {
        try {
            Path path = Path.of("src/test/resources/fixtures/bookstoscrapetest", fileName);
            return Jsoup.parse(Files.readString(path));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
