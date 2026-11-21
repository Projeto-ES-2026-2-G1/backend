package com.projeto.backend.dto;

import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import java.util.UUID;

public record CategoryResponse(
        UUID id,
        String name,
        Context context,
        CategoryType type,
        UUID userId
) {
}