package com.projeto.backend.services;

import com.projeto.backend.dto.CompanyCreateRequest;
import com.projeto.backend.dto.CompanyResponse;
import com.projeto.backend.exception.DuplicateCnpjException;
import com.projeto.backend.model.Company;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.CompanyRepository;
import com.projeto.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompanyServiceImpl implements CompanyService {

    private static final String CNPJ_UNIQUE_CONSTRAINT = "companies_cnpj_key";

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

        if (request.cnpj() != null && companyRepository.existsByCnpj(request.cnpj())) {
            throw new DuplicateCnpjException(request.cnpj());
        }

        boolean primaryCompany = Boolean.TRUE.equals(request.primaryCompany());
        if (primaryCompany) {
            demoteOtherPrimaryCompanies(userId, null);
        }

        Company company = new Company(
                request.name(),
                request.fantasyName(),
                request.businessType(),
                request.cnpj(),
                primaryCompany,
                user);

        Company saved = saveCompany(company, request.cnpj());
        return toResponse(saved);
    }

    @Override
    @Transactional
    public CompanyResponse updateCompany(UUID userId, UUID companyId, CompanyCreateRequest request) {
        Company company = findCompany(userId, companyId);

        if (request.cnpj() != null && companyRepository.existsByCnpjAndIdNot(request.cnpj(), companyId)) {
            throw new DuplicateCnpjException(request.cnpj());
        }

        if (Boolean.TRUE.equals(request.primaryCompany())) {
            demoteOtherPrimaryCompanies(userId, companyId);
        }

        company.setName(request.name());
        company.setFantasyName(request.fantasyName());
        company.setBusinessType(request.businessType());
        company.setCnpj(request.cnpj());
        if (request.primaryCompany() != null) {
            company.setPrimaryCompany(request.primaryCompany());
        }

        return toResponse(saveCompany(company, request.cnpj()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompanyResponse> getCompanies(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException("User not found: " + userId);
        }

        return companyRepository.findAllByUser_Id(userId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CompanyResponse getCompany(UUID userId, UUID companyId) {
        return toResponse(findCompany(userId, companyId));
    }

    @Override
    @Transactional
    public void deleteCompany(UUID userId, UUID companyId) {
        companyRepository.delete(findCompany(userId, companyId));
    }

    private Company findCompany(UUID userId, UUID companyId) {
        return companyRepository.findByIdAndUser_Id(companyId, userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Company not found for user: " + companyId));
    }

    private void demoteOtherPrimaryCompanies(UUID userId, UUID companyIdToKeep) {
        List<Company> companiesToDemote = new ArrayList<>();
        for (Company company : companyRepository.findAllByUser_IdAndPrimaryCompanyTrue(userId)) {
            if (!company.getId().equals(companyIdToKeep)) {
                company.setPrimaryCompany(false);
                companiesToDemote.add(company);
            }
        }
        if (!companiesToDemote.isEmpty()) {
            companyRepository.saveAllAndFlush(companiesToDemote);
        }
    }

    private Company saveCompany(Company company, String cnpj) {
        try {
            return companyRepository.saveAndFlush(company);
        } catch (DataIntegrityViolationException exception) {
            if (cnpj != null && isCnpjUniqueConstraintViolation(exception)) {
                throw new DuplicateCnpjException(cnpj);
            }
            throw exception;
        }
    }

    private boolean isCnpjUniqueConstraintViolation(DataIntegrityViolationException exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException constraintViolation
                    && CNPJ_UNIQUE_CONSTRAINT.equals(constraintViolation.getConstraintName())) {
                return true;
            }
        }
        return false;
    }

    private CompanyResponse toResponse(Company saved) {
        return new CompanyResponse(
                saved.getId(),
                saved.getName(),
                saved.getFantasyName(),
                saved.getBusinessType(),
                saved.getCnpj(),
                saved.getUser().getId(),
                saved.isPrimaryCompany());
    }
}
