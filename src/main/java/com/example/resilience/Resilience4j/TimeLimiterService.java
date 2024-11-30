package com.example.resilience.Resilience4j;


import io.github.resilience4j.timelimiter.TimeLimiter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Service
public class TimeLimiterService {

    @Autowired
    private TimeLimiter timeLimiter;

    public String executeTimeLimiter() {
        CompletableFuture<String> future = performSlowOperation();
        try {
            return timeLimiter.executeFutureSupplier(() -> future);
        } catch (Exception e) {
            return "Operation timed out!";
        }
    }

    public CompletableFuture<String> performSlowOperation() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(5000); // Simulate a slow operation (5 seconds)
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "Operation Completed";
        });
    }


//    public String authenticate(String username, String password) throws Throwable {
//        return Retry.decorateCheckedSupplier(retry,
//                CircuitBreaker.decorateCheckedSupplier(circuitBreaker, () -> {
//                    // Simulate SSO authentication logic
//                    if (Objects.equals(username, password)) {
//                        return "Authentication successful for user: " + username;
//                    }
//                    throw new RuntimeException("SSO service is down!");
//                })).get();
//    }
}
