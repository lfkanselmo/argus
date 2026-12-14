package com.argus.infrastructure.scraper.bookstoscrapetest;

import com.argus.infrastructure.scraper.PriceTextParser;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class BooksToScrapePriceExtractor {

    public Optional<BigDecimal> extractPrice(Document document) {
        Element element = document.selectFirst(".product_main .price_color");
        if (element == null) {
            return Optional.empty();
        }
        return PriceTextParser.parse(element.text());
    }
}
