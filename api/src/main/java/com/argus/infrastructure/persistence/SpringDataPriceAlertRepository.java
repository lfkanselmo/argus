package com.argus.infrastructure.persistence;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataPriceAlertRepository extends JpaRepository<PriceAlertEntity, Long> {

    List<PriceAlertEntity> findByProductIdOrderByTriggeredAtDesc(Long productId);

    List<PriceAlertEntity> findAllByOrderByTriggeredAtDesc();
}
