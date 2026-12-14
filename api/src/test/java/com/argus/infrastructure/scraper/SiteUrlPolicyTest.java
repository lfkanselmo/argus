package com.argus.infrastructure.scraper;

import java.util.List;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class SiteUrlPolicyTest {

    private static final List<String> DOMAINS = List.of("toscrape.com");

    @ParameterizedTest
    @ValueSource(
            strings = {
                "https://toscrape.com/libro",
                "https://books.toscrape.com/libro",
                "HTTPS://Books.ToScrape.com/",
                "https://xn--bcher-kva.toscrape.com/libro",
                "https://books.toscrape.com/libro?volver=@evil.com"
            })
    void admiteHttpsEnElDominioOEnUnSubdominio(String url) {
        assertThat(SiteUrlPolicy.isAllowed(url, DOMAINS)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "https://eviltoscrape.com/libro",
                "https://toscrape.com.evil.net/libro",
                "http://books.toscrape.com/libro",
                "https://books.toscrape.com:8443/libro",
                "https://usuario@books.toscrape.com/libro",
                "https://127.0.0.1/libro",
                "https://[::1]/libro",
                "https://toscrape.com./libro",
                "https://evil.com\\@books.toscrape.com/libro",
                "https://books.toscrape.com%40evil.com/libro",
                "https://bücher.toscrape.com/libro",
                "ftp://books.toscrape.com/libro",
                "sin-host",
                "https://sitio con espacios.com/libro"
            })
    void rechazaOtrosHostsEsquemasPuertosCredencialesYUrlsMalFormadas(String url) {
        assertThat(SiteUrlPolicy.isAllowed(url, DOMAINS)).isFalse();
    }
}
