package com.argus.infrastructure.scraper.mercadolibre;

import com.argus.infrastructure.scraper.PriceTextParser;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class MercadoLibrePriceExtractor {

    private static final Pattern JSON_LD_PRICE = Pattern.compile("\"price\"\\s*:\\s*\"?([0-9]+(?:[.,][0-9]+)?)\"?");

    private final List<Function<Document, Optional<String>>> candidates = List.of(
            doc -> attribute(doc, "meta[itemprop=price]", "content"),
            MercadoLibrePriceExtractor::jsonLdPrice,
            doc -> text(doc, ".ui-pdp-price__second-line .andes-money-amount__fraction")
    );

    public Optional<BigDecimal> extractPrice(Document document) {
        return candidates.stream()
                .map(candidate -> candidate.apply(document))
                .flatMap(Optional::stream)
                .map(PriceTextParser::parse)
                .flatMap(Optional::stream)
                .findFirst();
    }

    private static Optional<String> attribute(Document document, String selector, String attributeName) {
        Element element = document.selectFirst(selector);
        if (element == null) {
            return Optional.empty();
        }
        String value = element.attr(attributeName);
        return value.isBlank() ? Optional.empty() : Optional.of(value);
    }

    private static Optional<String> text(Document document, String selector) {
        Element element = document.selectFirst(selector);
        if (element == null) {
            return Optional.empty();
        }
        String value = element.text();
        return value.isBlank() ? Optional.empty() : Optional.of(value);
    }

    private static Optional<String> jsonLdPrice(Document document) {
        return document.select("script[type=application/ld+json]").stream()
                .map(Element::data)
                .map(JSON_LD_PRICE::matcher)
                .filter(Matcher::find)
                .map(matcher -> matcher.group(1))
                .findFirst();
    }
}
