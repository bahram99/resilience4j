package com.example.resilience.Resilience4j;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Random;
import java.util.function.Supplier;

@Service
public class PodAuthenticationService {
    private final Random random = new Random();
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public PodAuthenticationService(@Qualifier("podRetry") Retry podRetry,
                                    @Qualifier("podCircuitBreaker") CircuitBreaker podCircuitBreaker) {
        this.retry = podRetry;
        this.circuitBreaker = podCircuitBreaker;
    }

    private final RestTemplate restTemplate = new RestTemplate();
    private final String SAMPLE_API = "https://postman-echo.com/get?foo=bar";
    private final String FAKE_API = "https://postman-test.ir/get?foo=bar";

    public String podAuthentication(String address) {
        Supplier<String> primarySupplier = CircuitBreaker.decorateSupplier(circuitBreaker, () -> callPodApi(address));
        Supplier<String> fallbackSupplier = CircuitBreaker.decorateSupplier(circuitBreaker, this::callPodFallbackApi);

        try {
            System.out.println(circuitBreaker.getState());
            return primarySupplier.get();
        } catch (Exception e) {
            System.out.println("Primary API failed. Switching to fallback.");
            System.out.println(circuitBreaker.getState());
            return fallbackSupplier.get();
        }
    }

    public String callPodApi(String address) {
        String url = (address.isEmpty()) ? SAMPLE_API : FAKE_API;
        ResponseEntity<SampleDTO> responseEntity = restTemplate.getForEntity(url, SampleDTO.class);
        SampleDTO activity = responseEntity.getBody();
        System.out.println("Pod received: " + activity.getArgs());
        return activity.getArgs().get("foo").equals("bar") ? "All Date fetch from pod Api successfully" : activity.getArgs().get("foo");
    }

    public String callPodFallbackApi() {
        return "There was a problem communicating with pod server!!!!!";
    }

}
