package com.example.resilience.Resilience4j.business.pod;

import com.example.resilience.Resilience4j.dto.ResponseDTO;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Service
public class PodApiCallService {
    private final Random random = new Random();
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;
    private final RateLimiter defaultRateLimiter;
    private final ConcurrentHashMap<String, RateLimiter> ipRateLimiters = new ConcurrentHashMap<>();


    @Autowired
    private TimeLimiter timeLimiter;


    public PodApiCallService(@Qualifier("podRetry") Retry podRetry,
                             @Qualifier("podCircuitBreaker") CircuitBreaker podCircuitBreaker,
                             @Qualifier("customRateLimiter") RateLimiter rateLimiter) {
        this.retry = podRetry;
        this.circuitBreaker = podCircuitBreaker;
        this.defaultRateLimiter = rateLimiter;
    }

    private final RestTemplate restTemplate = new RestTemplate();
    private final String SAMPLE_API = "https://postman-echo.com/get?foo=bar";
    private final String FAKE_API = "https://postman-test.ir/get?foo=bar";


    // ****************** CircuitBreaker Pattern *****************************
    public String podAuthCircuitBreaker(String username) {
        Supplier<String> primarySupplier = CircuitBreaker.decorateSupplier(circuitBreaker, () -> callPodAuthenticationApi(username));
        Supplier<String> fallbackSupplier = CircuitBreaker.decorateSupplier(circuitBreaker, this::callPodFallbackApi);

        try {
            System.out.println(circuitBreaker.getState());
            return primarySupplier.get();
        } catch (Exception e) {
            System.out.println("Pod API failed. Switching to fallback.");
            System.out.println(circuitBreaker.getState());
            return fallbackSupplier.get();
        }
    }

    public String callPodAuthenticationApi(String address) {
        String url = (address.isEmpty()) ? FAKE_API : SAMPLE_API;
        ResponseEntity<ResponseDTO> responseEntity = restTemplate.getForEntity(url, ResponseDTO.class);
        ResponseDTO activity = responseEntity.getBody();
        System.out.println("Pod received: " + activity.getArgs());
        return activity.getArgs().get("foo").equals("bar") ? "All Date fetch from pod Api successfully" : activity.getArgs().get("foo");
    }

    public String callPodFallbackApi() {
        return "!!نام کاربری را وارد کنید";
    }


    // ****************** Retry Pattern *****************************
    public String podAuthRetry() {
        Supplier<String> retryableSupplier = Retry.decorateSupplier(retry, this::getUserDataFromPod);
        try {
            return retryableSupplier.get();
        } catch (Exception e) {
            return "Retry error Response: " + e.getMessage();
        }
    }

    public String getUserDataFromPod() {
        if (random.nextInt(10) < 7) {
            System.out.println("go to next pod api call");
            throw new RuntimeException("Pod user data service is unavailable");
        }
        return "one user data fetch successfully!!";
    }

    // ****************** TimeLimiter Pattern *****************************
    public String podAuthTimeLimiter() throws Exception {
        CompletableFuture<String> future = getAllUserDataFromPod();
            return timeLimiter.executeFutureSupplier(() -> future);
    }

    public CompletableFuture<String> getAllUserDataFromPod() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(5000); // Simulate a slow operation (5 seconds)
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "All user data fetch successfully!!";
        });
    }

    // ****************** CircuitBreaker & Retry Pattern *****************************
    public String podAuthCircuitBreakerAndRetry(String username) {

        Supplier<String> primarySupplier = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> callPodAuthenticationApi(username)));

        Supplier<String> fallbackSupplier = CircuitBreaker.decorateSupplier(circuitBreaker, this::callPodFallbackApi);

        try {
            System.out.println(circuitBreaker.getState());
            System.out.println("hi");
            return primarySupplier.get();
        } catch (Exception e) {
            System.out.println(circuitBreaker.getState());
            return fallbackSupplier.get();
        }
    }

    // ****************** RateLimiter Pattern *****************************
    public String podAuthRateLimiter(String clientIp) {
        RateLimiter ipRateLimiter = ipRateLimiters.computeIfAbsent(clientIp, ip ->
                RateLimiter.of(ip, defaultRateLimiter.getRateLimiterConfig()));

        if (ipRateLimiter.acquirePermission()) {
            return "Login attempt processed.";
        } else {
            throw new RuntimeException("Too many login attempts. Please try again later.");
        }
    }
}
