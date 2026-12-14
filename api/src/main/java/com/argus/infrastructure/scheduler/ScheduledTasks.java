package com.argus.infrastructure.scheduler;

import java.util.concurrent.atomic.AtomicBoolean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.argus.application.service.ScrapingOrchestrator;

@Component
class ScheduledTasks {

    private static final Logger log = LoggerFactory.getLogger(ScheduledTasks.class);

    private final ScrapingOrchestrator scrapingOrchestrator;
    private final AtomicBoolean running = new AtomicBoolean(false);

    ScheduledTasks(ScrapingOrchestrator scrapingOrchestrator) {
        this.scrapingOrchestrator = scrapingOrchestrator;
    }

    @Scheduled(cron = "${argus.scraping.cron}")
    void runScheduledScraping() {
        if (!running.compareAndSet(false, true)) {
            log.warn("Se salta esta corrida programada: la anterior todavia esta en curso");
            return;
        }
        try {
            scrapingOrchestrator.runScrapingCycle();
        } finally {
            running.set(false);
        }
    }
}
