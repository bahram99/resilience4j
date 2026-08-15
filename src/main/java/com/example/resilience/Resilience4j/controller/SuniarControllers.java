package com.example.resilience.Resilience4j.controller;

import com.example.resilience.Resilience4j.business.pod.PodApiCallService;
import com.example.resilience.Resilience4j.business.samaneh.SamanehApiCallService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
public class SuniarControllers {

    private final PodApiCallService podApiCallService;
    private final SamanehApiCallService samanehApiCallService;

    public SuniarControllers( PodApiCallService podApiCallService,
            SamanehApiCallService samanehApiCallService) {
        this.podApiCallService = podApiCallService;
        this.samanehApiCallService = samanehApiCallService;
    }


    @GetMapping("/pod/circuitBreaker")
    //@CircuitBreaker(name = "randomActivity", fallbackMethod = "fallbackRandomActivity")
    public String podAuthCircuitBreaker(@RequestParam String username) {
        return podApiCallService.podAuthCircuitBreaker(username);
    }

    @GetMapping("/samaneh/circuitBreaker")
    public String samanehGetTransactionCircuitBreaker(@RequestParam String transactionId) {
        return samanehApiCallService.samanehGetTransactionCircuitBreaker(transactionId);
    }

    @GetMapping("/pod/retry")
    public String podAuthRetry() {
        return podApiCallService.podAuthRetry();
    }

    @GetMapping("/samaneh/retry")
    public String samanehGetTransactionRetry() {
        return samanehApiCallService.samanehGetTransactionRetry();
    }

    @GetMapping("/pod/timelimiter")
    public String podAuthTimeLimiter() throws Exception {
        return podApiCallService.podAuthTimeLimiter();
    }

    @GetMapping("/samaneh/timelimiter")
    public String samanehGetTransactionTimeLimiter() throws Exception {
        return samanehApiCallService.samanehGetTransactionTimeLimiter();
    }

    @GetMapping("/pod/circuitBreakerAndRetry")
    public String podAuthCircuitBreakerAndRetry(@RequestParam String username) {
        return podApiCallService.podAuthCircuitBreakerAndRetry(username);
    }

    @GetMapping("/samaneh/circuitBreakerAndRetry")
    public String samanehGetTransactionCircuitBreakerAndRetry(@RequestParam String transactionId) {
        return samanehApiCallService.samanehGetTransactionCircuitBreakerAndRetry(transactionId);
    }

    @PostMapping("/pod/ratelimiter")
    public String login(HttpServletRequest request) {
        //String clientIp = request.getRemoteAddr();
        String clientIp = "192.168.10.20";
        return podApiCallService.podAuthRateLimiter(clientIp);
    }
}
