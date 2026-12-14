package com.argus.infrastructure.persistence;

import com.argus.domain.model.PriceAlert;
import com.argus.domain.port.PriceAlertRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
class JpaPriceAlertRepository implements PriceAlertRepository {

    private final SpringDataPriceAlertRepository springDataPriceAlertRepository;

    JpaPriceAlertRepository(SpringDataPriceAlertRepository springDataPriceAlertRepository) {
        this.springDataPriceAlertRepository = springDataPriceAlertRepository;
    }

    @Override
    public PriceAlert save(PriceAlert priceAlert) {
        return springDataPriceAlertRepository.save(PriceAlertEntity.fromDomain(priceAlert)).toDomain();
    }

    @Override
    public List<PriceAlert> findAll() {
        return springDataPriceAlertRepository.findAllByOrderByTriggeredAtDesc().stream()
                .map(PriceAlertEntity::toDomain).toList();
    }

    @Override
    public List<PriceAlert> findByProductId(Long productId) {
        return springDataPriceAlertRepository.findByProductIdOrderByTriggeredAtDesc(productId).stream()
                .map(PriceAlertEntity::toDomain).toList();
    }
}
