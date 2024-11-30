package com.example.resilience.actuator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class PodServiceHealthCheck {
    private final List<SsoProvider> providers = new ArrayList<>();
    private volatile SsoProvider activeProvider;

    @Autowired
    private ServiceHealthIndicator serviceHealthIndicator;

    public PodServiceHealthCheck() {
        this.providers.add(new SsoProvider("main","https://test.pod.ir/oauth2/authorize/?client_id=17861239a836046f19566e7f37d8ed72c&response_type=code&redirect_uri=http://suniar.pepapps.ir:8000&scope=profile&prompt=null"));
        this.providers.add(new SsoProvider("secondary","https://accounts.pod.ir/oauth2/authorize/?client_id=17861239a836046f19566e7f37d8ed72c&response_type=code&redirect_uri=http://suniar.pepapps.ir:8000&scope=profile&prompt=null"));
        this.activeProvider = providers.get(0);
    }

    @Scheduled(fixedRate = 60000)
    public SsoProvider getActiveProvider() {
        if (!isProviderAvailable(activeProvider)) {
            switchToNextAvailableProvider();
        }
        return activeProvider;
    }

    private boolean isProviderAvailable(SsoProvider provider) {
        try {
            Health health = serviceHealthIndicator.getHealthStatus(provider.getAuthUrl());
            return health.getStatus().equals(Status.UP);
        } catch (Exception e) {
            return false;
        }
    }

    private void switchToNextAvailableProvider() {
        for (SsoProvider provider : providers) {
            if (isProviderAvailable(provider)) {
                activeProvider = provider;
                System.out.println("active provider is : "+provider.getName());
                break;
            }
        }
    }
}
