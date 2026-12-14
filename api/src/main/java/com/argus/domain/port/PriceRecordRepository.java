package com.argus.domain.port;

import com.argus.domain.model.PriceRecord;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PriceRecordRepository {

    PriceRecord save(PriceRecord priceRecord);

    Optional<PriceRecord> findLatestValidByProductId(Long productId);

    List<PriceRecord> findRecentByProductId(Long productId, int limit);

    List<PriceRecord> findHistoryByProductId(Long productId, Instant from, Instant to);
}
