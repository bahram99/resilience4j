package com.example.resilience.Resilience4j;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import io.github.resilience4j.timelimiter.TimeLimiter;
import io.github.resilience4j.timelimiter.TimeLimiterConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class Resilience4jCustomConfig {

    @Bean
    public TimeLimiter customTimeLimiter() {
        TimeLimiterConfig config = TimeLimiterConfig.custom()
                .timeoutDuration(Duration.ofSeconds(2)) // Set timeout to 2 seconds
                .cancelRunningFuture(true) // Cancel the future if timeout occurs
                .build();
        return TimeLimiter.of(config);
    }

//    @Bean
//    public CircuitBreakerRegistry circuitBreakerRegistry() {
//        return CircuitBreakerRegistry.of(
//                CircuitBreakerConfig.custom()
//                        .failureRateThreshold(50) // Fail if 50% of calls fail
//                        .waitDurationInOpenState(Duration.ofSeconds(10)) // Wait 10 seconds before retrying
//                        .slidingWindowSize(5) // Use a sliding window of 10 calls
//                        .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED) // Count-based window
//                        .build());
//    }

    @Bean
    public Retry customRetry() {
        return Retry.of("customRetry", RetryConfig.custom()
                .maxAttempts(4) // Retry up to 5 times
                .waitDuration(Duration.ofSeconds(2)) // 2-second wait between retries
                .retryExceptions(RuntimeException.class) // Retry on RuntimeException
                .failAfterMaxAttempts(true) // Fail after all retries
                .build());
    }

    // this test case use default config for create circuitBreaker in CircuitBreakerService.class
    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        return CircuitBreakerRegistry.ofDefaults();
    }

    @Bean
    public CircuitBreaker sampleCircuitBreaker(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker("sampleCircuitBreaker");
    }

}
