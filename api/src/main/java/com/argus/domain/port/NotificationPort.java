package com.argus.domain.port;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;

public interface NotificationPort {

    void notifyPriceDrop(Product product, PriceRecord previous, PriceRecord current);

    void notifyParseFailure(Product product, int consecutiveFailures);
}
