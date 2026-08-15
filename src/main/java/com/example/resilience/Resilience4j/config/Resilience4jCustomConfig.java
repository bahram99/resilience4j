package com.example.resilience.Resilience4j.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Duration;

@Configuration
public class Resilience4jCustomConfig {

    @Bean
    public RateLimiter customRateLimiter() {
        RateLimiterConfig config = RateLimiterConfig.custom()
                .limitForPeriod(4) // Maximum 100 requests
                .limitRefreshPeriod(Duration.ofMinutes(1)) // Per minute
                .timeoutDuration(Duration.ofMillis(0)) // No wait for tokens
                .build();
        return RateLimiter.of("customRateLimiter", config);
    }

    @Bean
    public TimeLimiter customTimeLimiter() {

        TimeLimiterConfig config = TimeLimiterConfig.custom()
                .timeoutDuration(Duration.ofSeconds(4)) // Set timeout to 2 seconds
                .cancelRunningFuture(true) // Cancel the future if timeout occurs
                .build();
        return TimeLimiter.of(config);
    }

    @Bean
    @Primary
    public CircuitBreaker podCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50) // Fail if 50% of calls fail
                .waitDurationInOpenState(Duration.ofSeconds(10)) // Wait 10 seconds before retrying
                .slidingWindowSize(5) // Use a sliding window of 10 calls
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED) // Count-based window
                .build();
        return CircuitBreaker.of("podCircuitBreaker",config);
    }

    @Bean
    public CircuitBreaker samanehCircuitBreaker() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(50) // Fail if 70% of calls fail
                .waitDurationInOpenState(Duration.ofSeconds(10)) // Wait 10 seconds before retrying
                .slidingWindowSize(5) // Use a sliding window of 10 calls
                .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED) // Count-based window
                .build();
        return CircuitBreaker.of("samanehCircuitBreaker",config);
    }

    @Bean
    @Primary
    public Retry podRetry() {
        return Retry.of("podRetry", RetryConfig.custom()
                .maxAttempts(4) // Retry up to 5 times
                .waitDuration(Duration.ofSeconds(2)) // 2-second wait between retries
                .retryExceptions(Exception.class) // Retry on RuntimeException
                .failAfterMaxAttempts(true) // Fail after all retries
                .build());
    }

    @Bean
    public Retry samanehRetry() {
        return Retry.of("samanehRetry", RetryConfig.custom()
                .maxAttempts(2)
                .waitDuration(Duration.ofSeconds(2)) // 2-second wait between retries
                .retryExceptions(Exception.class) // Retry on RuntimeException
                .failAfterMaxAttempts(true) // Fail after all retries
                .build());
    }

    // this test case use default config for create circuitBreaker in CircuitBreakerService.class
//    @Bean
//    public CircuitBreakerRegistry circuitBreakerRegistry() {
//        return CircuitBreakerRegistry.ofDefaults();
//    }
//
//    @Bean
//    public CircuitBreaker sampleCircuitBreaker(CircuitBreakerRegistry registry) {
//        return registry.circuitBreaker("sampleCircuitBreaker");
//    }

}
