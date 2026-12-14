package com.argus.application.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.argus.domain.model.PriceAlert;
import com.argus.domain.model.PriceRecord;
import com.argus.domain.model.Product;
import com.argus.domain.model.ScrapeStatus;
import com.argus.domain.port.NotificationPort;
import com.argus.domain.port.PriceAlertRepository;
import com.argus.domain.port.PriceRecordRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlertServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");

    private static final int THRESHOLD = 3;
    private static final Product PRODUCT =
            new Product(1L, "https://articulo.mercadolibre.cl/MLC-1", "Producto", null, "mercadolibre", true, NOW);

    @Test
    void raisePriceDropPersisteYNotifica() {
        PriceAlertRepository priceAlertRepository = mock(PriceAlertRepository.class);
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        NotificationPort notificationPort = mock(NotificationPort.class);
        AlertService alertService =
                new AlertService(priceAlertRepository, priceRecordRepository, notificationPort, THRESHOLD);

        PriceRecord previous = PriceRecord.success(1L, new BigDecimal("500000"), NOW);
        PriceRecord current = PriceRecord.success(1L, new BigDecimal("400000"), NOW);
        PriceAlert alert = PriceAlert.priceDrop(1L, previous.price(), current.price(), NOW);

        alertService.raisePriceDrop(PRODUCT, alert, previous, current);

        verify(priceAlertRepository).save(alert);
        verify(notificationPort).notifyPriceDrop(PRODUCT, previous, current);
    }

    @Test
    void fechaElAvisoDeLaRachaConLaConsultaMasReciente() {
        PriceAlertRepository priceAlertRepository = mock(PriceAlertRepository.class);
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        AlertService alertService =
                new AlertService(priceAlertRepository, priceRecordRepository, mock(NotificationPort.class), THRESHOLD);
        Instant masReciente = NOW.plusSeconds(3);
        when(priceRecordRepository.findRecentByProductId(1L, THRESHOLD + 1))
                .thenReturn(List.of(
                        PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, masReciente),
                        PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW.plusSeconds(2)),
                        PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW.plusSeconds(1)),
                        PriceRecord.success(1L, BigDecimal.TEN, NOW)));

        alertService.checkParseFailureStreak(PRODUCT);

        ArgumentCaptor<PriceAlert> alert = ArgumentCaptor.forClass(PriceAlert.class);
        verify(priceAlertRepository).save(alert.capture());
        assertThat(alert.getValue().triggeredAt()).isEqualTo(masReciente);
    }

    @Test
    void avisaExactamenteEnElCicloEnQueLaRachaAlcanzaElUmbral() {
        PriceAlertRepository priceAlertRepository = mock(PriceAlertRepository.class);
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        NotificationPort notificationPort = mock(NotificationPort.class);
        AlertService alertService =
                new AlertService(priceAlertRepository, priceRecordRepository, notificationPort, THRESHOLD);

        List<PriceRecord> rachaFresca = List.of(
                PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW),
                PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW),
                PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW),
                PriceRecord.success(1L, BigDecimal.TEN, NOW));
        when(priceRecordRepository.findRecentByProductId(1L, THRESHOLD + 1)).thenReturn(rachaFresca);

        alertService.checkParseFailureStreak(PRODUCT);

        verify(priceAlertRepository).save(any());
        verify(notificationPort).notifyParseFailure(eq(PRODUCT), eq(THRESHOLD));
    }

    @Test
    void noAvisaDeNuevoSiLaRachaYaVeniaDesdeAntes() {
        PriceAlertRepository priceAlertRepository = mock(PriceAlertRepository.class);
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        NotificationPort notificationPort = mock(NotificationPort.class);
        AlertService alertService =
                new AlertService(priceAlertRepository, priceRecordRepository, notificationPort, THRESHOLD);

        List<PriceRecord> rachaVieja = List.of(
                PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW),
                PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW),
                PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW),
                PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW));
        when(priceRecordRepository.findRecentByProductId(1L, THRESHOLD + 1)).thenReturn(rachaVieja);

        alertService.checkParseFailureStreak(PRODUCT);

        verify(priceAlertRepository, never()).save(any());
        verify(notificationPort, never()).notifyParseFailure(any(), any(Integer.class));
    }

    @Test
    void noAvisaSiLaConsultaMasRecienteNoFueUnFalloDeLectura() {
        PriceAlertRepository priceAlertRepository = mock(PriceAlertRepository.class);
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        NotificationPort notificationPort = mock(NotificationPort.class);
        AlertService alertService =
                new AlertService(priceAlertRepository, priceRecordRepository, notificationPort, THRESHOLD);
        when(priceRecordRepository.findRecentByProductId(1L, THRESHOLD + 1))
                .thenReturn(List.of(
                        PriceRecord.success(1L, BigDecimal.TEN, NOW),
                        PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW),
                        PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW),
                        PriceRecord.success(1L, BigDecimal.TEN, NOW)));

        alertService.checkParseFailureStreak(PRODUCT);

        verify(priceAlertRepository, never()).save(any());
        verify(notificationPort, never()).notifyParseFailure(any(), any(Integer.class));
    }

    @Test
    void noAvisaSiTodaviaNoHayHistorialSuficiente() {
        PriceAlertRepository priceAlertRepository = mock(PriceAlertRepository.class);
        PriceRecordRepository priceRecordRepository = mock(PriceRecordRepository.class);
        NotificationPort notificationPort = mock(NotificationPort.class);
        AlertService alertService =
                new AlertService(priceAlertRepository, priceRecordRepository, notificationPort, THRESHOLD);

        when(priceRecordRepository.findRecentByProductId(1L, THRESHOLD + 1))
                .thenReturn(List.of(
                        PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW),
                        PriceRecord.failure(1L, ScrapeStatus.PARSE_ERROR, NOW)));

        alertService.checkParseFailureStreak(PRODUCT);

        verify(priceAlertRepository, never()).save(any());
    }
}
