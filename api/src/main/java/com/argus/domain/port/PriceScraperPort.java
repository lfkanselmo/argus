package com.argus.domain.port;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;

public interface PriceScraperPort {

    String siteKey();

    boolean supports(String url);

    PriceRecord scrape(Product product);
}
