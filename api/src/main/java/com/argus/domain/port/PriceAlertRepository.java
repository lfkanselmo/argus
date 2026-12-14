package com.argus.domain.port;

import java.util.List;

import com.argus.domain.model.PriceAlert;

public interface PriceAlertRepository {

    PriceAlert save(PriceAlert priceAlert);

    List<PriceAlert> findAll();

    List<PriceAlert> findByProductId(Long productId);
}
