package com.argus.infrastructure.scraper;

import java.net.URI;
import java.util.List;
import java.util.Locale;

public final class SiteUrlPolicy {

    private static final String REQUIRED_SCHEME = "https";
    private static final int DEFAULT_PORT = -1;

    private SiteUrlPolicy() {}

    public static boolean isAllowed(String url, List<String> domains) {
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            return false;
        }
        String host = uri.getHost();
        if (host == null
                || !REQUIRED_SCHEME.equalsIgnoreCase(uri.getScheme())
                || uri.getRawUserInfo() != null
                || uri.getPort() != DEFAULT_PORT) {
            return false;
        }
        String normalizedHost = host.toLowerCase(Locale.ROOT);
        return domains.stream()
                .anyMatch(domain -> normalizedHost.equals(domain) || normalizedHost.endsWith("." + domain));
    }
}
