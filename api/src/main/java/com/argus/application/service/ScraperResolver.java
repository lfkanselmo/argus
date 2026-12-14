package com.argus.application.service;

import java.util.List;

import org.springframework.stereotype.Component;

import com.argus.domain.exception.InvalidProductUrlException;
import com.argus.domain.port.PriceScraperPort;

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
