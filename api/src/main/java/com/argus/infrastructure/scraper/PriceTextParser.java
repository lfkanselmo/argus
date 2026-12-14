package com.argus.infrastructure.scraper;

import java.math.BigDecimal;
import java.util.Optional;

public final class PriceTextParser {

    private PriceTextParser() {
    }

    public static Optional<BigDecimal> parse(String rawValue) {
        String digitsAndSeparators = rawValue.replaceAll("[^0-9.,]", "");
        if (digitsAndSeparators.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new BigDecimal(normalizeSeparators(digitsAndSeparators)));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static String normalizeSeparators(String value) {
        boolean hasComma = value.contains(",");
        boolean hasDot = value.contains(".");
        if (hasComma && hasDot) {
            return value.lastIndexOf(',') > value.lastIndexOf('.')
                    ? value.replace(".", "").replace(",", ".")
                    : value.replace(",", "");
        }
        if (hasComma) {
            return isDecimalSeparator(value, ',') ? value.replace(",", ".") : value.replace(",", "");
        }
        if (hasDot) {
            return isDecimalSeparator(value, '.') ? value : value.replace(".", "");
        }
        return value;
    }

    private static boolean isDecimalSeparator(String value, char separator) {
        return value.length() - value.lastIndexOf(separator) - 1 == 2;
    }
}
