package com.argus.application.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.argus.domain.model.PriceAlert;
import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;
import com.argus.domain.port.NotificationPort;
import com.argus.domain.port.PriceAlertRepository;
import com.argus.domain.port.PriceRecordRepository;

@Component
public class AlertService {

    private final PriceAlertRepository priceAlertRepository;
    private final PriceRecordRepository priceRecordRepository;
    private final NotificationPort notificationPort;
    private final int parseErrorAlertThreshold;

    public AlertService(
            PriceAlertRepository priceAlertRepository,
            PriceRecordRepository priceRecordRepository,
            NotificationPort notificationPort,
            @Value("${argus.scraping.parse-error-alert-threshold}") int parseErrorAlertThreshold) {
        this.priceAlertRepository = priceAlertRepository;
        this.priceRecordRepository = priceRecordRepository;
        this.notificationPort = notificationPort;
        this.parseErrorAlertThreshold = parseErrorAlertThreshold;
    }

    public void raisePriceDrop(Product product, PriceAlert alert, PriceRecord previous, PriceRecord current) {
        priceAlertRepository.save(alert);
        notificationPort.notifyPriceDrop(product, previous, current);
    }

    public void checkParseFailureStreak(Product product) {
        List<PriceRecord> recentDesc =
                priceRecordRepository.findRecentByProductId(product.id(), parseErrorAlertThreshold + 1);
        if (!isFreshParseFailureStreak(recentDesc)) {
            return;
        }
        priceAlertRepository.save(
                PriceAlert.parseFailure(product.id(), recentDesc.getFirst().scrapedAt()));
        notificationPort.notifyParseFailure(product, parseErrorAlertThreshold);
    }

    private boolean isFreshParseFailureStreak(List<PriceRecord> recentDesc) {
        if (recentDesc.size() < parseErrorAlertThreshold + 1) {
            return false;
        }
        boolean lastNSonFallosDeParseo = recentDesc.subList(0, parseErrorAlertThreshold).stream()
                .allMatch(record -> record.status() == ScrapeStatus.PARSE_ERROR);
        boolean elAnteriorNoLoEra = recentDesc.get(parseErrorAlertThreshold).status() != ScrapeStatus.PARSE_ERROR;
        return lastNSonFallosDeParseo && elAnteriorNoLoEra;
    }
}
