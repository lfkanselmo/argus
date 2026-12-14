package com.argus.infrastructure.scraper;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PriceTextParserTest {

    @Test
    void leeUnPrecioSinSeparadores() {
        assertThat(PriceTextParser.parse("$459990")).contains(new BigDecimal("459990"));
    }

    @Test
    void interpretaLaComaFinalComoDecimalCuandoTambienHayPuntoDeMiles() {
        assertThat(PriceTextParser.parse("$ 1.234,56")).contains(new BigDecimal("1234.56"));
    }

    @Test
    void interpretaElPuntoFinalComoDecimalCuandoTambienHayComaDeMiles() {
        assertThat(PriceTextParser.parse("US$ 1,234.56")).contains(new BigDecimal("1234.56"));
    }

    @Test
    void interpretaUnaComaSeguidaDeDosDigitosComoDecimal() {
        assertThat(PriceTextParser.parse("12,50 €")).contains(new BigDecimal("12.50"));
    }

    @Test
    void interpretaUnaComaSeguidaDeTresDigitosComoSeparadorDeMiles() {
        assertThat(PriceTextParser.parse("1,234")).contains(new BigDecimal("1234"));
    }

    @Test
    void interpretaUnPuntoSeguidoDeDosDigitosComoDecimal() {
        assertThat(PriceTextParser.parse("£51.77")).contains(new BigDecimal("51.77"));
    }

    @Test
    void interpretaUnPuntoSeguidoDeTresDigitosComoSeparadorDeMiles() {
        assertThat(PriceTextParser.parse("$ 459.990")).contains(new BigDecimal("459990"));
    }

    @Test
    void devuelveVacioSiElTextoNoTieneDigitos() {
        assertThat(PriceTextParser.parse("Precio no disponible")).isEmpty();
    }

    @Test
    void devuelveVacioSiElTextoEstaVacio() {
        assertThat(PriceTextParser.parse("")).isEmpty();
    }

    @Test
    void devuelveVacioSiSoloHaySeparadoresSinDigitos() {
        assertThat(PriceTextParser.parse(".")).isEmpty();
    }
}
