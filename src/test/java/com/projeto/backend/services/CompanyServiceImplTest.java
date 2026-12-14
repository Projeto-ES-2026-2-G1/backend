package com.projeto.backend.services;

import com.projeto.backend.dto.CompanyCreateRequest;
import com.projeto.backend.dto.CompanyResponse;
import com.projeto.backend.exception.DuplicateCnpjException;
import com.projeto.backend.model.BusinessType;
import com.projeto.backend.model.Company;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.CompanyRepository;
import com.projeto.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CompanyServiceImplTest {

    @Mock
    private CompanyRepository companyRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CompanyServiceImpl companyService;

    @Test
    void shouldTranslateCnpjUniqueConstraintViolationToDuplicateCnpjException() {
        UUID userId = UUID.randomUUID();
        String cnpj = "12345678000190";
        User user = new User("12345678901", "Maria Silva", "password-hash", "maria@example.com", null);
        CompanyCreateRequest request = new CompanyCreateRequest(
                "Empresa",
                null,
                BusinessType.COMERCIO,
                cnpj,
                false);
        DataIntegrityViolationException databaseException = new DataIntegrityViolationException(
                "Duplicate CNPJ",
                new ConstraintViolationException(
                        "Duplicate CNPJ",
                        new SQLException("duplicate key"),
                        "companies_cnpj_key"));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(companyRepository.existsByCnpj(cnpj)).thenReturn(false);
        when(companyRepository.saveAndFlush(any(Company.class))).thenThrow(databaseException);

        DuplicateCnpjException exception = assertThrows(
                DuplicateCnpjException.class,
                () -> companyService.createCompany(userId, request));

        assertEquals("A company with CNPJ " + cnpj + " already exists", exception.getMessage());
        verify(companyRepository).saveAndFlush(any(Company.class));
    }

    @Test
    void shouldListCompaniesOwnedByUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(true);
        when(companyRepository.findAllByUser_Id(userId)).thenReturn(List.of(company()));

        List<CompanyResponse> responses = companyService.getCompanies(userId);

        assertEquals(1, responses.size());
        assertEquals("Empresa", responses.getFirst().name());
    }

    @Test
    void shouldNotListCompaniesForMissingUser() {
        UUID userId = UUID.randomUUID();
        when(userRepository.existsById(userId)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> companyService.getCompanies(userId));
    }

    @Test
    void shouldFindCompanyOwnedByUser() {
        UUID userId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        when(companyRepository.findByIdAndUser_Id(companyId, userId)).thenReturn(Optional.of(company()));

        assertEquals("Empresa", companyService.getCompany(userId, companyId).name());
    }

    @Test
    void shouldNotFindCompanyOwnedByAnotherUser() {
        UUID userId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        when(companyRepository.findByIdAndUser_Id(companyId, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> companyService.getCompany(userId, companyId));
    }

    @Test
    void shouldDeleteCompanyOwnedByUser() {
        UUID userId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        Company company = company();
        when(companyRepository.findByIdAndUser_Id(companyId, userId)).thenReturn(Optional.of(company));

        companyService.deleteCompany(userId, companyId);

        verify(companyRepository).delete(company);
    }

    @Test
    void shouldNotDeleteCompanyOwnedByAnotherUser() {
        UUID userId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        when(companyRepository.findByIdAndUser_Id(companyId, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> companyService.deleteCompany(userId, companyId));

        verify(companyRepository, never()).delete(any());
    }

    @Test
    void shouldRethrowDataIntegrityViolationWhenNotCnpjConstraint() {
        UUID userId = UUID.randomUUID();
        User user = new User("12345678901", "Maria Silva", "password-hash", "maria@example.com", null);
        CompanyCreateRequest request = new CompanyCreateRequest(
                "Empresa",
                null,
                BusinessType.COMERCIO,
                "12345678000190",
                false);
        DataIntegrityViolationException databaseException = new DataIntegrityViolationException(
                "Other violation",
                new ConstraintViolationException(
                        "Other violation",
                        new SQLException("other"),
                        "other_constraint_key"));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(companyRepository.existsByCnpj(request.cnpj())).thenReturn(false);
        when(companyRepository.saveAndFlush(any(Company.class))).thenThrow(databaseException);

        assertThrows(DataIntegrityViolationException.class,
                () -> companyService.createCompany(userId, request));
    }

    @Test
    void shouldRethrowDataIntegrityViolationWhenCnpjIsNull() {
        UUID userId = UUID.randomUUID();
        User user = new User("12345678901", "Maria Silva", "password-hash", "maria@example.com", null);
        CompanyCreateRequest request = new CompanyCreateRequest(
                "Empresa",
                null,
                BusinessType.COMERCIO,
                null,
                false);
        DataIntegrityViolationException databaseException = new DataIntegrityViolationException(
                "Duplicate CNPJ",
                new ConstraintViolationException(
                        "Duplicate CNPJ",
                        new SQLException("duplicate key"),
                        "companies_cnpj_key"));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(companyRepository.saveAndFlush(any(Company.class))).thenThrow(databaseException);

        assertThrows(DataIntegrityViolationException.class,
                () -> companyService.createCompany(userId, request));
    }

    @Test
    void shouldRethrowDataIntegrityViolationWhenCauseIsNotConstraintViolation() {
        UUID userId = UUID.randomUUID();
        User user = new User("12345678901", "Maria Silva", "password-hash", "maria@example.com", null);
        CompanyCreateRequest request = new CompanyCreateRequest(
                "Empresa",
                null,
                BusinessType.COMERCIO,
                "12345678000190",
                false);
        DataIntegrityViolationException databaseException = new DataIntegrityViolationException(
                "Database error", new RuntimeException("some error"));

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(companyRepository.existsByCnpj(request.cnpj())).thenReturn(false);
        when(companyRepository.saveAndFlush(any(Company.class))).thenThrow(databaseException);

        assertThrows(DataIntegrityViolationException.class,
                () -> companyService.createCompany(userId, request));
    }

    @Test
    void shouldDemoteOtherPrimaryCompaniesOnCreate() {
        UUID userId = UUID.randomUUID();
        User user = new User("12345678901", "Maria Silva", "password-hash", "maria@example.com", null);
        CompanyCreateRequest request = new CompanyCreateRequest(
                "Nova Matriz",
                null,
                BusinessType.COMERCIO,
                null,
                true);

        Company existingPrimary = new Company("Antiga Matriz", null, BusinessType.COMERCIO, null, true, user);
        ReflectionTestUtils.setField(existingPrimary, "id", UUID.randomUUID());

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(companyRepository.findAllByUser_IdAndPrimaryCompanyTrue(userId)).thenReturn(List.of(existingPrimary));
        when(companyRepository.saveAndFlush(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CompanyResponse response = companyService.createCompany(userId, request);

        assertEquals("Nova Matriz", response.name());
        verify(companyRepository).saveAllAndFlush(any());
    }

    @Test
    void shouldDemoteOtherPrimaryCompaniesOnUpdate() {
        UUID userId = UUID.randomUUID();
        UUID companyId = UUID.randomUUID();
        User user = new User("12345678901", "Maria Silva", "password-hash", "maria@example.com", null);
        Company company = new Company("Empresa", null, BusinessType.COMERCIO, null, false, user);
        ReflectionTestUtils.setField(company, "id", companyId);

        CompanyCreateRequest request = new CompanyCreateRequest(
                "Empresa Atualizada",
                null,
                BusinessType.COMERCIO,
                null,
                true);

        Company otherPrimary = new Company("Outra Matriz", null, BusinessType.COMERCIO, null, true, user);
        ReflectionTestUtils.setField(otherPrimary, "id", UUID.randomUUID());

        when(companyRepository.findByIdAndUser_Id(companyId, userId)).thenReturn(Optional.of(company));
        when(companyRepository.findAllByUser_IdAndPrimaryCompanyTrue(userId))
                .thenReturn(List.of(company, otherPrimary));
        when(companyRepository.saveAndFlush(any(Company.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CompanyResponse response = companyService.updateCompany(userId, companyId, request);

        assertEquals("Empresa Atualizada", response.name());
        verify(companyRepository).saveAllAndFlush(any());
    }

    private Company company() {
        User user = new User("12345678901", "Maria Silva", "password-hash", "maria@example.com", null);
        return new Company("Empresa", null, BusinessType.COMERCIO, null, false, user);
    }
}
