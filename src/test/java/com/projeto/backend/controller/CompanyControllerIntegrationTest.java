package com.projeto.backend.controller;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.BusinessType;
import com.projeto.backend.model.Company;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.CompanyRepository;
import com.projeto.backend.repository.UserRepository;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CompanyControllerIntegrationTest extends AbstractIntegrationTest {

    private static final String PASSWORD_HASH =
            "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private CompanyRepository companies;

    private User createUser() {
        String document = String.format(
                "%011d",
                ThreadLocalRandom.current().nextLong(100_000_000_000L));
        return users.saveAndFlush(new User(
                document,
                "Maria Silva",
                PASSWORD_HASH,
                UUID.randomUUID() + "@example.com",
                null));
    }

    @Test
    void shouldCreateCompanyForUser() throws Exception {
        User user = createUser();
        String request = """
                {
                  "name": "Empresa Maria",
                  "fantasyName": "Maria Store",
                  "businessType": "COMERCIO",
                  "cnpj": "12345678000190",
                  "primaryCompany": true
                }
                """;

        mockMvc.perform(post("/api/users/{userId}/companies", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.name").value("Empresa Maria"))
                .andExpect(jsonPath("$.businessType").value("COMERCIO"))
                .andExpect(jsonPath("$.userId").value(user.getId().toString()))
                .andExpect(jsonPath("$.primaryCompany").value(true))
                .andExpect(jsonPath("$.password").doesNotExist());

        Company saved = companies.findAllByUser_Id(user.getId()).getFirst();
        assertEquals(BusinessType.COMERCIO, saved.getBusinessType());
        assertEquals("12345678000190", saved.getCnpj());
        assertEquals("Maria Store", saved.getFantasyName());
    }

    @Test
    void shouldRejectInvalidCompanyRequest() throws Exception {
        User user = createUser();
        String request = """
                {
                  "name": "Empresa inválida",
                  "businessType": "TIPO_INVALIDO",
                  "cnpj": "12.345.678/0001-90"
                }
                """;

        mockMvc.perform(post("/api/users/{userId}/companies", user.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        String request = """
                {
                  "name": "Empresa Maria",
                  "businessType": "SERVICOS"
                }
                """;

        mockMvc.perform(post("/api/users/{userId}/companies", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateCompanyOwnedByUser() throws Exception {
        User user = createUser();
        Company company = companies.saveAndFlush(new Company(
                "Nome antigo",
                "Fantasia antiga",
                BusinessType.COMERCIO,
                null,
                false,
                user));
        String request = """
                {
                  "name": "Nome atualizado",
                  "fantasyName": "Fantasia atualizada",
                  "businessType": "SERVICOS",
                  "primaryCompany": true
                }
                """;

        mockMvc.perform(put("/api/users/{userId}/companies/{companyId}", user.getId(), company.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(company.getId().toString()))
                .andExpect(jsonPath("$.name").value("Nome atualizado"))
                .andExpect(jsonPath("$.fantasyName").value("Fantasia atualizada"))
                .andExpect(jsonPath("$.businessType").value("SERVICOS"))
                .andExpect(jsonPath("$.primaryCompany").value(true));

        Company updated = companies.findById(company.getId()).orElseThrow();
        assertEquals("Nome atualizado", updated.getName());
        assertEquals(BusinessType.SERVICOS, updated.getBusinessType());
        assertNull(updated.getCnpj());
    }

    @Test
    void shouldNotUpdateCompanyOwnedByAnotherUser() throws Exception {
        User owner = createUser();
        User anotherUser = createUser();
        Company company = companies.saveAndFlush(new Company(
                "Empresa do proprietário",
                null,
                BusinessType.COMERCIO,
                null,
                false,
                owner));
        String request = """
                {
                  "name": "Tentativa de alteração",
                  "businessType": "OUTROS"
                }
                """;

        mockMvc.perform(put(
                        "/api/users/{userId}/companies/{companyId}",
                        anotherUser.getId(),
                        company.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNotFound());

        assertEquals("Empresa do proprietário", companies.findById(company.getId()).orElseThrow().getName());
    }

    @Test
    void shouldRejectInvalidCompanyUpdate() throws Exception {
        User user = createUser();
        Company company = companies.saveAndFlush(new Company(
                "Empresa",
                null,
                BusinessType.COMERCIO,
                null,
                false,
                user));
        String request = """
                {
                  "name": "Nome",
                  "businessType": "TIPO_INVALIDO"
                }
                """;

        mockMvc.perform(put("/api/users/{userId}/companies/{companyId}", user.getId(), company.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }
}
