package com.projeto.backend.dto;

import com.projeto.backend.model.BusinessType;
import java.util.UUID;

public record CompanyResponse(
        UUID id,
        String name,
        String fantasyName,
        BusinessType businessType,
        String cnpj,
        UUID userId,
        boolean primaryCompany
) {
}
