package com.projeto.backend.repository;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.BusinessType;
import com.projeto.backend.model.Company;
import com.projeto.backend.model.User;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CompanyRepositoryIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";

    @Autowired
    private CompanyRepository companies;

    @Autowired
    private UserRepository users;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private User createUser(String document, String email) {
        return users.saveAndFlush(new User(document, "Maria Silva", PASSWORD_HASH, email, null));
    }

    private String uniqueCnpj() {
        return String.format("%014d", ThreadLocalRandom.current().nextLong(100_000_000_000_000L));
    }

    @Test
    void shouldPersistCompanyAndFindItByOwner() {
        User owner = createUser("12345678901", "maria@example.com");
        Company company = new Company("Empresa Maria", "Maria Store", BusinessType.COMERCIO, null, true, owner);

        Company saved = companies.saveAndFlush(company);

        assertNotNull(saved.getId());
        assertTrue(saved.isPrimaryCompany());
        assertEquals(owner.getId(), saved.getUser().getId());
        assertEquals(List.of(saved), companies.findAllByUser_Id(owner.getId()));
        assertEquals(List.of(saved), companies.findAllByUser_IdAndPrimaryCompanyTrue(owner.getId()));
    }

    @Test
    void shouldRejectMoreThanOnePrimaryCompanyForSameUser() {
        User owner = createUser("12345678902", "maria2@example.com");
        companies.saveAndFlush(
                new Company("Empresa principal", null, BusinessType.COMERCIO, null, true, owner));
        Company anotherPrimary = new Company(
                "Outra empresa principal",
                null,
                BusinessType.SERVICOS,
                null,
                true,
                owner);

        assertThrows(DataIntegrityViolationException.class, () -> companies.saveAndFlush(anotherPrimary));
    }

    @Test
    void shouldDeleteCompaniesWhenOwnerIsDeleted() {
        User owner = createUser("12345678903", "maria3@example.com");
        Company company = companies.saveAndFlush(
                new Company("Empresa Maria", null, BusinessType.COMERCIO, null, false, owner));

        jdbcTemplate.update("DELETE FROM users WHERE id = ?", owner.getId());

        Integer remainingCompanies = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM companies WHERE id = ?",
                Integer.class,
                company.getId());
        assertEquals(0, remainingCompanies);
    }

    @Test
    void shouldAllowCompanyWithoutCnpj() {
        User owner = createUser("98765432100", "joao@example.com");

        Company saved = companies.saveAndFlush(
                new Company("Empresa João", null, BusinessType.SERVICOS, null, false, owner));

        assertNull(saved.getCnpj());
    }

    @Test
    void shouldRejectInvalidCnpj() {
        User owner = createUser("11122233344", "ana@example.com");
        Company invalid = new Company("Empresa Ana", null, BusinessType.COMERCIO, "12.345.678/0001-90", false, owner);

        assertThrows(ConstraintViolationException.class, () -> companies.saveAndFlush(invalid));
    }

    @Test
    void shouldRejectDuplicateCnpj() {
        User owner = createUser("22233344455", "carlos@example.com");
        String cnpj = uniqueCnpj();
        companies.saveAndFlush(new Company("Empresa A", null, BusinessType.COMERCIO, cnpj, false, owner));
        Company duplicate = new Company("Empresa B", null, BusinessType.SERVICOS, cnpj, false, owner);

        assertThrows(DataIntegrityViolationException.class, () -> companies.saveAndFlush(duplicate));
    }

    @Test
    void shouldPersistEveryAllowedBusinessType() {
        User owner = createUser("33344455566", "business-types@example.com");

        for (BusinessType businessType : BusinessType.values()) {
            companies.saveAndFlush(new Company(
                    "Empresa " + businessType,
                    null,
                    businessType,
                    null,
                    false,
                    owner));
        }

        assertEquals(BusinessType.values().length, companies.findAllByUser_Id(owner.getId()).size());
    }

    @Test
    void shouldRejectBusinessTypeOutsideAllowedOptionsInDatabase() {
        User owner = createUser("44455566677", "invalid-business-type@example.com");

        assertThrows(DataIntegrityViolationException.class, () -> jdbcTemplate.update(
                "INSERT INTO companies (name, business_type, user_id) VALUES (?, ?, ?)",
                "Empresa inválida",
                "INVALIDO",
                owner.getId()));
    }

    @Test
    void shouldRejectMissingBusinessType() {
        User owner = createUser("55566677788", "missing-business-type@example.com");
        Company invalid = new Company("Empresa", null, null, null, false, owner);

        assertThrows(ConstraintViolationException.class, () -> companies.saveAndFlush(invalid));
    }
}
