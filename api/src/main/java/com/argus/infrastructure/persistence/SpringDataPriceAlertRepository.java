package com.argus.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface SpringDataPriceAlertRepository extends JpaRepository<PriceAlertEntity, Long> {

    List<PriceAlertEntity> findByProductIdOrderByTriggeredAtDesc(Long productId);

    List<PriceAlertEntity> findAllByOrderByTriggeredAtDesc();
}
