package com.example.resilience.Resilience4j;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Random;
import java.util.function.Supplier;

@Service
public class CircuitBreakerService {

    private final Random random = new Random();
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public CircuitBreakerService(CircuitBreaker sampleCircuitBreaker, Retry retry) {
        this.circuitBreaker = sampleCircuitBreaker;
        this.retry = retry;
    }

    private final RestTemplate restTemplate = new RestTemplate();
    private final String SAMPLE_API = "https://postman-echo.com/get?foo=bar";
    private final String FAKE_API =   "https://postman-test.ir/get?foo=bar";

    public String callSamplePostmanAPI(String address) {
        Supplier<String> primarySupplier = CircuitBreaker.decorateSupplier(circuitBreaker, () -> callPrimaryApi(address));

        Supplier<String> fallbackSupplier = CircuitBreaker.decorateSupplier(circuitBreaker, this::callFallbackApi);

        try {
            System.out.println(circuitBreaker.getState());
            return primarySupplier.get();
        } catch (Exception e) {
            System.out.println("Primary API failed. Switching to fallback.");
            System.out.println(circuitBreaker.getState());
            return fallbackSupplier.get();
        }
    }

    public String circuitBreakerAndRetry(String address) {

        Supplier<String> primarySupplier = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> callWithRetry(address)));

        Supplier<String> fallbackSupplier = CircuitBreaker.decorateSupplier(circuitBreaker, this::callFallbackApi);

        try {
            System.out.println(circuitBreaker.getState());
            return primarySupplier.get();
        } catch (Exception e) {
            System.out.println("Primary API failed. Switching to fallback.");
            System.out.println(circuitBreaker.getState());
            return fallbackSupplier.get();
        }
    }

    public String callPrimaryApi(String address) {
        String url = (address.isEmpty()) ? SAMPLE_API : FAKE_API;
        ResponseEntity<SampleDTO> responseEntity = restTemplate.getForEntity(url, SampleDTO.class);
        SampleDTO activity = responseEntity.getBody();
        System.out.println("Sample received: " + activity.getArgs());
        return activity.getArgs().get("foo");
    }

    public String callWithRetry(String address) {
        System.out.println("call with retry started");
        String url = (address.isEmpty()) ? SAMPLE_API : FAKE_API;
        ResponseEntity<SampleDTO> responseEntity = restTemplate.getForEntity(url, SampleDTO.class);
        SampleDTO activity = responseEntity.getBody();
        System.out.println("Sample received: " + activity.getArgs());
        return activity.getArgs().get("foo");
    }

    public String callFallbackApi() {
        return "this is fail message!!!!!";
    }
}
