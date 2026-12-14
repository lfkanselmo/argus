package com.argus.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.ScrapeStatus;
import com.argus.domain.port.PriceRecordRepository;

@Repository
class JpaPriceRecordRepository implements PriceRecordRepository {

    private final SpringDataPriceRecordRepository springDataPriceRecordRepository;

    JpaPriceRecordRepository(SpringDataPriceRecordRepository springDataPriceRecordRepository) {
        this.springDataPriceRecordRepository = springDataPriceRecordRepository;
    }

    @Override
    public PriceRecord save(PriceRecord priceRecord) {
        return springDataPriceRecordRepository
                .save(PriceRecordEntity.fromDomain(priceRecord))
                .toDomain();
    }

    @Override
    public Optional<PriceRecord> findLatestValidByProductId(Long productId) {
        return springDataPriceRecordRepository
                .findFirstByProductIdAndStatusOrderByScrapedAtDesc(productId, ScrapeStatus.OK)
                .map(PriceRecordEntity::toDomain);
    }

    @Override
    public List<PriceRecord> findRecentByProductId(Long productId, int limit) {
        return springDataPriceRecordRepository
                .findByProductIdOrderByScrapedAtDesc(productId, PageRequest.of(0, limit))
                .stream()
                .map(PriceRecordEntity::toDomain)
                .toList();
    }

    @Override
    public List<PriceRecord> findHistoryByProductId(Long productId, Instant from, Instant to) {
        return springDataPriceRecordRepository
                .findByProductIdAndScrapedAtBetweenOrderByScrapedAtAsc(productId, from, to)
                .stream()
                .map(PriceRecordEntity::toDomain)
                .toList();
    }
}
