package com.projeto.backend.dto;

import com.projeto.backend.model.BusinessType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CompanyCreateRequest(
        @NotBlank @Size(max = 120) String name,
        @Size(max = 120) String fantasyName,
        @NotNull BusinessType businessType,
        @Pattern(regexp = "^\\d{14}$") String cnpj,
        boolean primaryCompany
) {
}
