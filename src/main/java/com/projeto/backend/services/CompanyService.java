package com.projeto.backend.services;

import com.projeto.backend.dto.CompanyCreateRequest;
import com.projeto.backend.dto.CompanyResponse;
import java.util.List;
import java.util.UUID;

public interface CompanyService {

    CompanyResponse createCompany(UUID userId, CompanyCreateRequest request);

    CompanyResponse updateCompany(UUID userId, UUID companyId, CompanyCreateRequest request);

    List<CompanyResponse> getCompanies(UUID userId);

    CompanyResponse getCompany(UUID userId, UUID companyId);

    void deleteCompany(UUID userId, UUID companyId);
}
