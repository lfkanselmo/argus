package com.argus.infrastructure.persistence;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.argus.domain.model.PriceAlert;
import com.argus.domain.port.PriceAlertRepository;

@Repository
class JpaPriceAlertRepository implements PriceAlertRepository {

    private final SpringDataPriceAlertRepository springDataPriceAlertRepository;

    JpaPriceAlertRepository(SpringDataPriceAlertRepository springDataPriceAlertRepository) {
        this.springDataPriceAlertRepository = springDataPriceAlertRepository;
    }

    @Override
    public PriceAlert save(PriceAlert priceAlert) {
        return springDataPriceAlertRepository
                .save(PriceAlertEntity.fromDomain(priceAlert))
                .toDomain();
    }

    @Override
    public List<PriceAlert> findAll() {
        return springDataPriceAlertRepository.findAllByOrderByTriggeredAtDesc().stream()
                .map(PriceAlertEntity::toDomain)
                .toList();
    }

    @Override
    public List<PriceAlert> findByProductId(Long productId) {
        return springDataPriceAlertRepository.findByProductIdOrderByTriggeredAtDesc(productId).stream()
                .map(PriceAlertEntity::toDomain)
                .toList();
    }
}
