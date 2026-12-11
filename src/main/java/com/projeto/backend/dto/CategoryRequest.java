package com.projeto.backend.dto;

import com.projeto.backend.model.Context;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        Context context
) {
}