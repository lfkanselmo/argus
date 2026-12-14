package com.argus.infrastructure.scheduler;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

import com.argus.application.service.ScrapingOrchestrator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class ScheduledTasksTest {

    private static final long WAIT_SECONDS = 5;

    private final ScrapingOrchestrator scrapingOrchestrator = mock(ScrapingOrchestrator.class);
    private final ScheduledTasks scheduledTasks = new ScheduledTasks(scrapingOrchestrator);

    @Test
    void ejecutaUnCicloDeConsultaEnCadaCorridaProgramada() {
        scheduledTasks.runScheduledScraping();

        verify(scrapingOrchestrator).runScrapingCycle();
    }

    @Test
    void permiteUnaNuevaCorridaCuandoLaAnteriorTermino() {
        scheduledTasks.runScheduledScraping();

        scheduledTasks.runScheduledScraping();

        verify(scrapingOrchestrator, times(2)).runScrapingCycle();
    }

    @Test
    void saltaLaCorridaSiLaAnteriorSigueEnCurso() throws Exception {
        CountDownLatch cycleStarted = new CountDownLatch(1);
        CountDownLatch releaseCycle = new CountDownLatch(1);
        doAnswer(invocation -> {
                    cycleStarted.countDown();
                    releaseCycle.await(WAIT_SECONDS, TimeUnit.SECONDS);
                    return null;
                })
                .when(scrapingOrchestrator)
                .runScrapingCycle();
        CompletableFuture<Void> firstRun = CompletableFuture.runAsync(scheduledTasks::runScheduledScraping);
        assertThat(cycleStarted.await(WAIT_SECONDS, TimeUnit.SECONDS)).isTrue();

        scheduledTasks.runScheduledScraping();

        releaseCycle.countDown();
        firstRun.get(WAIT_SECONDS, TimeUnit.SECONDS);
        verify(scrapingOrchestrator, times(1)).runScrapingCycle();
    }

    @Test
    void liberaElTurnoAunqueElCicloAnteriorFalle() {
        doThrow(new IllegalStateException("fallo inesperado"))
                .doNothing()
                .when(scrapingOrchestrator)
                .runScrapingCycle();
        assertThatThrownBy(scheduledTasks::runScheduledScraping).isInstanceOf(IllegalStateException.class);

        scheduledTasks.runScheduledScraping();

        verify(scrapingOrchestrator, times(2)).runScrapingCycle();
    }
}
