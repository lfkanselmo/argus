package com.argus.application.service;

import com.argus.domain.exception.InvalidProductUrlException;
import com.argus.domain.port.PriceScraperPort;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ScraperResolver {

    private final List<PriceScraperPort> scrapers;

    public ScraperResolver(List<PriceScraperPort> scrapers) {
        this.scrapers = scrapers;
    }

    public PriceScraperPort resolve(String url) {
        return scrapers.stream()
                .filter(scraper -> scraper.supports(url))
                .findFirst()
                .orElseThrow(() -> new InvalidProductUrlException(url));
    }
}
