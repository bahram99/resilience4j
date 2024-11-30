package com.example.resilience.Resilience4j;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.function.Supplier;

@Service
public class RetryService {

    private final Random random = new Random();

    private final CircuitBreaker circuitBreaker;
    private final Retry retry;


    public RetryService(CircuitBreakerRegistry circuitBreakerRegistry, Retry retry) {
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker("ssoCircuitBreaker");
        this.retry = retry;
    }

    public String callUnstableService() {
        Supplier<String> retryableSupplier = Retry.decorateSupplier(retry, this::unstableMethod);

        try {
            return retryableSupplier.get();
        } catch (Exception e) {
            return "Default Response: " + e.getMessage();
        }
    }

    public String unstableMethod() {
        if (random.nextInt(10) < 7) {
            System.out.println("go to next try");
            throw new RuntimeException("Service is unavailable");
        }
        return "Success!";
    }


    public String callPrimaryApi(String user, String pass) {
        return simulateApiCall(user, pass);
    }

    public String callFallbackApi(String user, String pass) {
        return simulateApiCall(user, pass);
    }

    private String simulateApiCall(String user, String pass) {
        if (user.equals(pass)) {
            return "api call Success!!!!";
        } else {
            throw new RuntimeException("api call Failure");
        }
    }

    public String fetchData(String user, String pass) {
        // Wrap the primary API call with CircuitBreaker and Retry
        //Supplier<String> primarySupplier = CircuitBreaker.decorateSupplier(circuitBreaker,
        //      Retry.decorateSupplier(retry, () -> callPrimaryApi(user, pass)));
        Supplier<String> primarySupplier = CircuitBreaker.decorateSupplier(circuitBreaker,
                () -> callPrimaryApi(user, pass));

        // Wrap the fallback API call with CircuitBreaker
        Supplier<String> fallbackSupplier = CircuitBreaker.decorateSupplier(circuitBreaker,
                () -> callFallbackApi(user, pass));

        // Try primary API, fallback to secondary on failure
        try {
            return primarySupplier.get();
        } catch (Exception e) {
            System.out.println("Primary API failed. Switching to fallback.");
            return fallbackSupplier.get();
        }
    }

}
