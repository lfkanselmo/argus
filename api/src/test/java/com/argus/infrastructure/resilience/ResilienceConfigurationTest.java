package com.argus.infrastructure.resilience;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

import com.argus.TestcontainersConfiguration;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.RetryRegistry;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class ResilienceConfigurationTest {

    private static final String SITE = "mercadolibre";

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Autowired
    private RetryRegistry retryRegistry;

    @Autowired
    private RateLimiterRegistry rateLimiterRegistry;

    @Test
    void elCircuitBreakerDelSitioUsaLaConfiguracionDeLaAplicacion() {
        var config = circuitBreakerRegistry.circuitBreaker(SITE).getCircuitBreakerConfig();

        assertThat(config.getSlidingWindowSize()).isEqualTo(10);
        assertThat(config.getFailureRateThreshold()).isEqualTo(50f);
    }

    @Test
    void losReintentosDelSitioUsanLaConfiguracionDeLaAplicacion() {
        assertThat(retryRegistry.retry(SITE).getRetryConfig().getMaxAttempts()).isEqualTo(3);
    }

    @Test
    void elLimitadorDelSitioUsaLaConfiguracionDeLaAplicacion() {
        assertThat(rateLimiterRegistry.rateLimiter(SITE).getRateLimiterConfig().getLimitForPeriod())
                .isEqualTo(1);
    }
}
