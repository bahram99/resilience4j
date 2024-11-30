package com.example.resilience.actuator;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;


@Component
public class ServiceHealthIndicator implements HealthIndicator {

    private final RestTemplate restTemplate = new RestTemplate();
    private String remoteServiceUrl;


    @Override
    public Health getHealth(boolean includeDetails) {
        return HealthIndicator.super.getHealth(includeDetails);
    }

    public Health getHealthStatus(String serviceUrl){
        this.remoteServiceUrl = serviceUrl;
        return health();
    }

    @Override
    public Health health() {
        try {
            ResponseEntity<String> response = restTemplate.getForEntity(remoteServiceUrl, String.class);
            return response.getStatusCode().equals(HttpStatus.OK) ?
                    Health.up().withDetail("RemoteService", "Available").withDetail("URL", remoteServiceUrl).build() :
                    Health.down().withDetail("RemoteService", "Unavailable").withDetail("URL", remoteServiceUrl).build();
        } catch (Exception e) {
            return Health.down(e).withDetail("RemoteService", "Error").withDetail("URL", remoteServiceUrl).build();
        }
    }
}
