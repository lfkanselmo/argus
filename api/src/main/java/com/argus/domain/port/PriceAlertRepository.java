package com.argus.domain.port;

import com.argus.domain.model.PriceAlert;

import java.util.List;

public interface PriceAlertRepository {

    PriceAlert save(PriceAlert priceAlert);

    List<PriceAlert> findAll();

    List<PriceAlert> findByProductId(Long productId);
}
