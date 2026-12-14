package com.argus.infrastructure.api;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.argus.application.dto.PriceAlertResponse;
import com.argus.domain.port.PriceAlertRepository;

@RestController
@RequestMapping("/api/v1/alerts")
class AlertController {

    private final PriceAlertRepository priceAlertRepository;

    AlertController(PriceAlertRepository priceAlertRepository) {
        this.priceAlertRepository = priceAlertRepository;
    }

    @GetMapping
    List<PriceAlertResponse> findAll() {
        return priceAlertRepository.findAll().stream()
                .map(PriceAlertResponse::of)
                .toList();
    }
}
