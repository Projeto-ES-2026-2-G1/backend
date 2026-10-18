package com.projeto.backend.services;

import com.projeto.backend.dto.CompanyCreateRequest;
import com.projeto.backend.dto.CompanyResponse;
import java.util.UUID;

public interface CompanyService {

    CompanyResponse createCompany(UUID userId, CompanyCreateRequest request);

    CompanyResponse updateCompany(UUID userId, UUID companyId, CompanyCreateRequest request);
}
