package com.projeto.backend.services;

import com.projeto.backend.dto.DatabaseHealthResponse;

public interface DatabaseHealthService {
    DatabaseHealthResponse checkHealth();
}
