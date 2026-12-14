package com.argus.infrastructure.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.argus.domain.model.ScrapeStatus;

interface SpringDataPriceRecordRepository extends JpaRepository<PriceRecordEntity, Long> {

    Optional<PriceRecordEntity> findFirstByProductIdAndStatusOrderByScrapedAtDesc(Long productId, ScrapeStatus status);

    List<PriceRecordEntity> findByProductIdOrderByScrapedAtDesc(Long productId, Pageable pageable);

    List<PriceRecordEntity> findByProductIdAndScrapedAtBetweenOrderByScrapedAtAsc(
            Long productId, Instant from, Instant to);
}
