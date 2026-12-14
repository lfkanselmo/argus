package com.argus.infrastructure.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class ResilientHttpClient {

    private final CircuitBreakerRegistry circuitBreakerRegistry;
    private final RetryRegistry retryRegistry;
    private final RateLimiterRegistry rateLimiterRegistry;

    public ResilientHttpClient(CircuitBreakerRegistry circuitBreakerRegistry,
                                RetryRegistry retryRegistry,
                                RateLimiterRegistry rateLimiterRegistry) {
        this.circuitBreakerRegistry = circuitBreakerRegistry;
        this.retryRegistry = retryRegistry;
        this.rateLimiterRegistry = rateLimiterRegistry;
    }

    public String fetch(String siteKey, Supplier<String> httpCall) {
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(siteKey);
        Retry retry = retryRegistry.retry(siteKey);
        RateLimiter rateLimiter = rateLimiterRegistry.rateLimiter(siteKey);

        Supplier<String> rateLimited = RateLimiter.decorateSupplier(rateLimiter, httpCall);
        Supplier<String> circuitProtected = CircuitBreaker.decorateSupplier(circuitBreaker, rateLimited);
        Supplier<String> retried = Retry.decorateSupplier(retry, circuitProtected);

        return retried.get();
    }
}
