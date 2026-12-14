package com.argus.infrastructure.scraper.mercadolibre;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class MercadoLibrePriceExtractorTest {

    private final MercadoLibrePriceExtractor extractor = new MercadoLibrePriceExtractor();

    @Test
    void extraeElPrecioDesdeElMetaSchemaOrg() {
        assertThat(extractor.extractPrice(loadFixture("precio-meta.html")))
                .contains(new BigDecimal("459990"));
    }

    @Test
    void extraeElPrecioDesdeElJsonLd() {
        assertThat(extractor.extractPrice(loadFixture("precio-jsonld.html")))
                .contains(new BigDecimal("459990"));
    }

    @Test
    void extraeElPrecioDesdeElTextoVisibleConPuntoDeMiles() {
        assertThat(extractor.extractPrice(loadFixture("precio-visible.html")))
                .contains(new BigDecimal("459990"));
    }

    @Test
    void distingueElPuntoDecimalDelPuntoDeMiles() {
        assertThat(extractor.extractPrice(loadFixture("precio-decimales.html")))
                .contains(new BigDecimal("459.99"));
    }

    @Test
    void devuelveVacioSiNingunSelectorEncuentraElPrecio() {
        assertThat(extractor.extractPrice(loadFixture("sin-precio.html"))).isEmpty();
    }

    private Document loadFixture(String fileName) {
        try {
            Path path = Path.of("src/test/resources/fixtures/mercadolibre", fileName);
            String html = Files.readString(path);
            return Jsoup.parse(html);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
