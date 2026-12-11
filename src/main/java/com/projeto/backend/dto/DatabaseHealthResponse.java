package com.projeto.backend.dto;

public record DatabaseHealthResponse(String status, String database, long latencyMs) {
}
