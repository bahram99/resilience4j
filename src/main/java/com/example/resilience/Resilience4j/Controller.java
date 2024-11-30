package com.example.resilience.Resilience4j;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class Controller {

    private final TimeLimiterService timeLimiterService;
    private final RetryService RetryService;
    private final CircuitBreakerService circuitBreakerService;
    private final RetryService retryService;

    public Controller(TimeLimiterService timeLimiterService, RetryService RetryService,
                      CircuitBreakerService circuitBreakerService,RetryService retryService) {
        this.RetryService = RetryService;
        this.timeLimiterService = timeLimiterService;
        this.circuitBreakerService = circuitBreakerService;
        this.retryService = retryService;
    }

    @GetMapping("/circuitBreaker")
    //@CircuitBreaker(name = "randomActivity", fallbackMethod = "fallbackRandomActivity")
    public String getRandomActivity() {
        return circuitBreakerService.callSamplePostmanAPI();
    }

    @GetMapping("/circuitRetry")
    public String circuitBreakerAndRetry() {
        return circuitBreakerService.circuitBreakerAndRetry();
    }

    @GetMapping("/login4j")
    public String login(@RequestParam String user,@RequestParam String pass) throws Throwable {
        return RetryService.fetchData(user, pass);
    }


    @GetMapping("/timelimiter")
    public String handleSlowOperation() {
        return timeLimiterService.executeTimeLimiter();
    }

    @GetMapping("/retry")
    public String retry() {
        return retryService.callUnstableService();
    }
}
