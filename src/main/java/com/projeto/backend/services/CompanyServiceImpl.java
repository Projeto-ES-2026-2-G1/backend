package com.projeto.backend.services;

import com.projeto.backend.dto.CompanyCreateRequest;
import com.projeto.backend.dto.CompanyResponse;
import com.projeto.backend.model.Company;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.CompanyRepository;
import com.projeto.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;

    public CompanyServiceImpl(CompanyRepository companyRepository, UserRepository userRepository) {
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public CompanyResponse createCompany(UUID userId, CompanyCreateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + userId));

        Company company = new Company(
                request.name(),
                request.fantasyName(),
                request.businessType(),
                request.cnpj(),
                user);
        company.setPrimaryCompany(request.primaryCompany());

        Company saved = companyRepository.save(company);
        return new CompanyResponse(
                saved.getId(),
                saved.getName(),
                saved.getFantasyName(),
                saved.getBusinessType(),
                saved.getCnpj(),
                user.getId(),
                saved.isPrimaryCompany());
    }
}
