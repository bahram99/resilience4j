package com.example.resilience.Resilience4j.business.samaneh;

import com.example.resilience.Resilience4j.dto.ResponseDTO;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.timelimiter.TimeLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Service
public class SamanehApiCallService {

    private final Random random = new Random();
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    @Autowired
    private TimeLimiter timeLimiter;

    public SamanehApiCallService(@Qualifier("samanehRetry") Retry samanehRetry,
                                 @Qualifier("samanehCircuitBreaker") CircuitBreaker samanehCircuitBreaker) {
        this.retry = samanehRetry;
        this.circuitBreaker = samanehCircuitBreaker;
    }

    private final RestTemplate restTemplate = new RestTemplate();
    private final String SAMPLE_API = "https://postman-echo.com/get?foo=bar";
    private final String FAKE_API = "https://postman-test.ir/get?foo=bar";

    public String samanehGetTransactionCircuitBreaker(String transactionId) {
        Supplier<String> primarySupplier = CircuitBreaker.decorateSupplier(circuitBreaker, () -> callSamanehTransactionApi(transactionId));
        Supplier<String> fallbackSupplier = CircuitBreaker.decorateSupplier(circuitBreaker, this::callSamanehFallbackApi);

        try {
            System.out.println(circuitBreaker.getState());
            return primarySupplier.get();
        } catch (Exception e) {
            System.out.println("Primary API failed. Switching to fallback.");
            System.out.println(circuitBreaker.getState());
            return fallbackSupplier.get();
        }
    }

    public String callSamanehTransactionApi(String transactionId) {
        String url = (transactionId.isEmpty()) ? FAKE_API : SAMPLE_API;
        ResponseEntity<ResponseDTO> responseEntity = restTemplate.getForEntity(url, ResponseDTO.class);
        ResponseDTO activity = responseEntity.getBody();
        System.out.println("Samaneh received: " + activity.getArgs());
        return activity.getArgs().get("foo").equals("bar") ? "All Transaction fetch from Samaneh Api successfully" : activity.getArgs().get("foo");
    }

    public String callSamanehFallbackApi() {
        return "!!لطفا شماره تراکنش را وارد کنید";
    }

    // ****************** Retry Pattern *****************************
    public String samanehGetTransactionRetry() {
        Supplier<String> retryableSupplier = Retry.decorateSupplier(retry, this::getOneTransactionFromSamaneh);
        try {
            return retryableSupplier.get();
        } catch (Exception e) {
            return "Retry error Response: " + e.getMessage();
        }
    }

    public String getOneTransactionFromSamaneh() {
        if (random.nextInt(10) < 7) {
            System.out.println("go to next samaneh api call");
            throw new RuntimeException("Samaneh get transaction service is unavailable");
        }
        return "one transaction fetch successfully!!";
    }

    // ****************** TimeLimiter Pattern *****************************
    public String samanehGetTransactionTimeLimiter() throws Exception {
        CompletableFuture<String> future = getAllTransactionFromSamaneh();
            return timeLimiter.executeFutureSupplier(() -> future);
    }

    public CompletableFuture<String> getAllTransactionFromSamaneh() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(5000); // Simulate a slow operation (5 seconds)
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "All transactions fetch successfully!!";
        });
    }

    // ****************** CircuitBreaker & Retry Pattern *****************************
    public String samanehGetTransactionCircuitBreakerAndRetry(String transactionId) {

        Supplier<String> primarySupplier = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> callSamanehTransactionApi(transactionId)));

        Supplier<String> fallbackSupplier = CircuitBreaker.decorateSupplier(circuitBreaker, this::callSamanehFallbackApi);

        try {
            System.out.println(circuitBreaker.getState());
            return primarySupplier.get();
        } catch (Exception e) {
            System.out.println(circuitBreaker.getState());
            return fallbackSupplier.get();
        }
    }
}
