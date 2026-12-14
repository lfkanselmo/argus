package com.argus.infrastructure.resilience;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.retry.RetryRegistry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ResilientHttpClientTest {

    private RetryRegistry retryRegistry;
    private RateLimiterRegistry rateLimiterRegistry;

    @BeforeEach
    void setUp() {
        retryRegistry = RetryRegistry.of(RetryConfig.custom()
                .maxAttempts(3)
                .waitDuration(Duration.ofMillis(5))
                .build());
        rateLimiterRegistry = RateLimiterRegistry.of(RateLimiterConfig.custom()
                .limitForPeriod(1000)
                .limitRefreshPeriod(Duration.ofMillis(1))
                .timeoutDuration(Duration.ofSeconds(1))
                .build());
    }

    @Test
    void reintentaHastaTenerExito() {
        ResilientHttpClient client =
                new ResilientHttpClient(CircuitBreakerRegistry.ofDefaults(), retryRegistry, rateLimiterRegistry);

        AtomicInteger attempts = new AtomicInteger();
        Supplier<String> flaky = () -> {
            if (attempts.incrementAndGet() < 3) {
                throw new RuntimeException("timeout simulado");
            }
            return "<html>ok</html>";
        };

        String result = client.fetch("test-site", flaky);

        assertThat(result).isEqualTo("<html>ok</html>");
        assertThat(attempts.get()).isEqualTo(3);
    }

    @Test
    void abreElCircuitoTrasFallosSostenidosYDejaDeInvocarElSupplier() {
        CircuitBreakerRegistry circuitBreakerRegistry = CircuitBreakerRegistry.of(CircuitBreakerConfig.custom()
                .slidingWindowSize(4)
                .minimumNumberOfCalls(4)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMinutes(1))
                .build());
        ResilientHttpClient client =
                new ResilientHttpClient(circuitBreakerRegistry, retryRegistry, rateLimiterRegistry);

        AtomicInteger callCount = new AtomicInteger();
        Supplier<String> siempreFalla = () -> {
            callCount.incrementAndGet();
            throw new RuntimeException("sitio caido");
        };

        for (int i = 0; i < 4; i++) {
            assertThatThrownBy(() -> client.fetch("otro-sitio", siempreFalla)).isInstanceOf(RuntimeException.class);
        }
        int llamadasConElCircuitoAunCerrado = callCount.get();

        assertThatThrownBy(() -> client.fetch("otro-sitio", siempreFalla))
                .isInstanceOf(CallNotPermittedException.class);

        assertThat(callCount.get()).isEqualTo(llamadasConElCircuitoAunCerrado);
    }
}
