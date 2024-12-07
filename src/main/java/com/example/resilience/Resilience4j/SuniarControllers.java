package com.example.resilience.Resilience4j;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SuniarControllers {

    private final TimeLimiterService timeLimiterService;
    private final RetryService retryService;
    private final CircuitBreakerService circuitBreakerService;
    private final PodAuthenticationService podAuthenticationService;
    private final SamanehApiCallService samanehApiCallService;


    public SuniarControllers(TimeLimiterService timeLimiterService,
                             CircuitBreakerService circuitBreakerService,
                             RetryService retryService, PodAuthenticationService podAuthenticationService,
                             SamanehApiCallService samanehApiCallService) {
        this.timeLimiterService = timeLimiterService;
        this.circuitBreakerService = circuitBreakerService;
        this.retryService = retryService;
        this.podAuthenticationService = podAuthenticationService;
        this.samanehApiCallService = samanehApiCallService;
    }

    @GetMapping("/pod/circuitBreaker")
    //@CircuitBreaker(name = "randomActivity", fallbackMethod = "fallbackRandomActivity")
    public String podAuth(@RequestParam String address) {
        return podAuthenticationService.podAuthentication(address);
    }

    @GetMapping("/samaneh/circuitBreaker")
    public String samanehApiCall(@RequestParam String address) {
        return samanehApiCallService.getDataFromSamaneh(address);
    }

    @GetMapping("/circuitRetry")
    public String circuitBreakerAndRetry(@RequestParam String address) {
        return circuitBreakerService.circuitBreakerAndRetry(address);
    }

    @GetMapping("/login4j")
    public String login(@RequestParam String user,@RequestParam String pass) throws Throwable {
        return retryService.fetchData(user, pass);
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
