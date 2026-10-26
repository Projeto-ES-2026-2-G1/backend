package com.projeto.backend.common.logging.listener;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

class StartupLoggingListenerTest {

    @Test
    void shouldLogWhenNoActiveProfilesConfigured() {
        MockEnvironment environment = new MockEnvironment();
        environment.setProperty("spring.application.name", "test-service");
        environment.setProperty("server.port", "8080");

        StartupLoggingListener listener = new StartupLoggingListener(environment);
        listener.onApplicationEvent(null);
    }

    @Test
    void shouldLogWhenActiveProfilesConfigured() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("prod", "k8s");
        environment.setProperty("spring.application.name", "test-service");
        environment.setProperty("server.port", "8080");

        StartupLoggingListener listener = new StartupLoggingListener(environment);
        listener.onApplicationEvent(null);
    }
}
