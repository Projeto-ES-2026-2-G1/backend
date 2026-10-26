package com.projeto.backend.common.logging.service;

import java.util.Map;

public interface LoggingService {
    void info(String message, Object... args);
    void warn(String message, Object... args);
    void error(String message, Throwable throwable);
    void logEvent(String eventName, Map<String, Object> attributes);
}
