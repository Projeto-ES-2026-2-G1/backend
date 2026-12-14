package com.projeto.backend.controller;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.BusinessType;
import com.projeto.backend.model.Company;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.CompanyRepository;
import com.projeto.backend.repository.UserRepository;
import com.projeto.backend.security.DpopTestSupport;
import com.projeto.backend.services.AccessTokenService;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    private AccessTokenService accessTokenService;

    private final DpopTestSupport device = new DpopTestSupport();

    @Autowired
    private CompanyRepository companies;

    private RequestPostProcessor authenticatedAs(User user) {
        return device.authorization(accessTokenService.issueToken(user.getId(), device.binding()).token());
    }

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

    private String uniqueCnpj() {
        return String.format("%014d", ThreadLocalRandom.current().nextLong(100_000_000_000_000L));
    }

    @Test
    void shouldCreateCompanyForUser() throws Exception {
        User user = createUser();
        String cnpj = uniqueCnpj();
        String request = """
                {%n\
                  "name": "Empresa Maria",%n\
                  "fantasyName": "Maria Store",%n\
                  "businessType": "COMERCIO",%n\
                  "cnpj": "%s",%n\
                  "primaryCompany": true%n\
                }%n\
                """.formatted(cnpj);

        mockMvc.perform(post("/api/users/{userId}/companies", user.getId())
                        .with(authenticatedAs(user))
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
        assertEquals(cnpj, saved.getCnpj());
        assertEquals("Maria Store", saved.getFantasyName());
    }

    @Test
    void shouldReplaceExistingPrimaryCompanyWhenCreatingCompany() throws Exception {
        User user = createUser();
        Company previousPrimary = companies.saveAndFlush(new Company(
                "Empresa principal anterior",
                null,
                BusinessType.COMERCIO,
                null,
                true,
                user));
        String request = """
                {
                  "name": "Nova empresa principal",
                  "businessType": "SERVICOS",
                  "primaryCompany": true
                }
                """;

        mockMvc.perform(post("/api/users/{userId}/companies", user.getId())
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.primaryCompany").value(true));

        assertFalse(companies.findById(previousPrimary.getId()).orElseThrow().isPrimaryCompany());
        assertEquals(1, companies.findAllByUser_IdAndPrimaryCompanyTrue(user.getId()).size());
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
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldHidePathOfAnotherUser() throws Exception {
        User caller = createUser();
        UUID userId = UUID.randomUUID();
        String request = """
                {
                  "name": "Empresa Maria",
                  "businessType": "SERVICOS"
                }
                """;

        mockMvc.perform(post("/api/users/{userId}/companies", userId)
                        .with(authenticatedAs(caller))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));
    }

    @Test
    void shouldRejectDuplicateCnpjWhenCreatingCompany() throws Exception {
        User user = createUser();
        String cnpj = uniqueCnpj();
        companies.saveAndFlush(new Company(
                "Empresa existente",
                null,
                BusinessType.COMERCIO,
                cnpj,
                false,
                user));
        String request = """
                {%n\
                  "name": "Empresa duplicada",%n\
                  "businessType": "SERVICOS",%n\
                  "cnpj": "%s"%n\
                }%n\
                """.formatted(cnpj);

        mockMvc.perform(post("/api/users/{userId}/companies", user.getId())
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("A company with CNPJ " + cnpj + " already exists"));
    }

    @Test
    void shouldUpdateCompanyOwnedByUser() throws Exception {
        User user = createUser();
        String cnpj = uniqueCnpj();
        Company company = companies.saveAndFlush(new Company(
                "Nome antigo",
                "Fantasia antiga",
                BusinessType.COMERCIO,
                cnpj,
                false,
                user));
        String request = """
                {%n\
                  "name": "Nome atualizado",%n\
                  "fantasyName": "Fantasia atualizada",%n\
                  "businessType": "SERVICOS",%n\
                  "cnpj": "%s",%n\
                  "primaryCompany": true%n\
                }%n\
                """.formatted(cnpj);

        mockMvc.perform(put("/api/users/{userId}/companies/{companyId}", user.getId(), company.getId())
                        .with(authenticatedAs(user))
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
        assertEquals(cnpj, updated.getCnpj());
    }

    @Test
    void shouldReplaceExistingPrimaryCompanyWhenUpdatingCompany() throws Exception {
        User user = createUser();
        Company previousPrimary = companies.saveAndFlush(new Company(
                "Empresa principal anterior",
                null,
                BusinessType.COMERCIO,
                null,
                true,
                user));
        Company target = companies.saveAndFlush(new Company(
                "Empresa a promover",
                null,
                BusinessType.SERVICOS,
                null,
                false,
                user));
        String request = """
                {
                  "name": "Nova empresa principal",
                  "businessType": "SERVICOS",
                  "primaryCompany": true
                }
                """;

        mockMvc.perform(put(
                                "/api/users/{userId}/companies/{companyId}",
                                user.getId(),
                                target.getId())
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.primaryCompany").value(true));

        assertFalse(companies.findById(previousPrimary.getId()).orElseThrow().isPrimaryCompany());
        assertTrue(companies.findById(target.getId()).orElseThrow().isPrimaryCompany());
        assertEquals(1, companies.findAllByUser_IdAndPrimaryCompanyTrue(user.getId()).size());
    }

    @Test
    void shouldKeepPrimaryCompanyWhenUpdateOmitsPrimaryCompany() throws Exception {
        User user = createUser();
        Company company = companies.saveAndFlush(new Company(
                "Empresa principal",
                null,
                BusinessType.COMERCIO,
                null,
                true,
                user));
        String request = """
                {
                  "name": "Empresa principal atualizada",
                  "businessType": "COMERCIO"
                }
                """;

        mockMvc.perform(put("/api/users/{userId}/companies/{companyId}", user.getId(), company.getId())
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.primaryCompany").value(true));

        assertTrue(companies.findById(company.getId()).orElseThrow().isPrimaryCompany());
    }

    @Test
    void shouldRejectDuplicateCnpjWhenUpdatingCompany() throws Exception {
        User owner = createUser();
        User anotherOwner = createUser();
        String cnpj = uniqueCnpj();
        companies.saveAndFlush(new Company(
                "Empresa com CNPJ",
                null,
                BusinessType.COMERCIO,
                cnpj,
                false,
                anotherOwner));
        Company target = companies.saveAndFlush(new Company(
                "Empresa a atualizar",
                null,
                BusinessType.SERVICOS,
                null,
                false,
                owner));
        String request = """
                {%n\
                  "name": "Empresa atualizada",%n\
                  "businessType": "SERVICOS",%n\
                  "cnpj": "%s"%n\
                }%n\
                """.formatted(cnpj);

        mockMvc.perform(put(
                                "/api/users/{userId}/companies/{companyId}",
                                owner.getId(),
                                target.getId())
                        .with(authenticatedAs(owner))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("A company with CNPJ " + cnpj + " already exists"));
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
                        .with(authenticatedAs(anotherUser))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(
                        "Company not found for user: " + company.getId()));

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
                        .with(authenticatedAs(user))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldListCompaniesOwnedByUser() throws Exception {
        User owner = createUser();
        User anotherUser = createUser();
        String cnpj = uniqueCnpj();
        Company first = companies.saveAndFlush(new Company(
                "Empresa Principal",
                "Principal Store",
                BusinessType.COMERCIO,
                cnpj,
                true,
                owner));
        Company second = companies.saveAndFlush(new Company(
                "Empresa Secundaria",
                null,
                BusinessType.SERVICOS,
                null,
                false,
                owner));
        companies.saveAndFlush(new Company(
                "Empresa de Outro Usuario",
                null,
                BusinessType.INDUSTRIA,
                null,
                true,
                anotherUser));

        mockMvc.perform(get("/api/users/{userId}/companies", owner.getId())
                        .with(authenticatedAs(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].id", hasItem(first.getId().toString())))
                .andExpect(jsonPath("$[*].id", hasItem(second.getId().toString())))
                .andExpect(jsonPath("$[?(@.id == '" + first.getId() + "')].name", hasItem("Empresa Principal")))
                .andExpect(jsonPath("$[?(@.id == '" + first.getId() + "')].fantasyName", hasItem("Principal Store")))
                .andExpect(jsonPath("$[?(@.id == '" + first.getId() + "')].businessType", hasItem("COMERCIO")))
                .andExpect(jsonPath("$[?(@.id == '" + first.getId() + "')].cnpj", hasItem(cnpj)))
                .andExpect(jsonPath("$[?(@.id == '" + first.getId() + "')].primaryCompany", hasItem(true)))
                .andExpect(jsonPath("$[?(@.id == '" + second.getId() + "')].primaryCompany", hasItem(false)));
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoCompanies() throws Exception {
        User user = createUser();

        mockMvc.perform(get("/api/users/{userId}/companies", user.getId())
                        .with(authenticatedAs(user)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void shouldHideCompaniesListOfAnotherUser() throws Exception {
        User owner = createUser();
        User caller = createUser();
        companies.saveAndFlush(new Company(
                "Empresa Privada",
                null,
                BusinessType.COMERCIO,
                null,
                true,
                owner));

        mockMvc.perform(get("/api/users/{userId}/companies", owner.getId())
                        .with(authenticatedAs(caller)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Not found"));
    }

    @Test
    void shouldGetCompanyOwnedByUser() throws Exception {
        User owner = createUser();
        String cnpj = uniqueCnpj();
        Company company = companies.saveAndFlush(new Company(
                "Empresa Maria",
                "Maria Store",
                BusinessType.SERVICOS,
                cnpj,
                true,
                owner));

        mockMvc.perform(get("/api/users/{userId}/companies/{companyId}", owner.getId(), company.getId())
                        .with(authenticatedAs(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(company.getId().toString()))
                .andExpect(jsonPath("$.name").value("Empresa Maria"))
                .andExpect(jsonPath("$.fantasyName").value("Maria Store"))
                .andExpect(jsonPath("$.businessType").value("SERVICOS"))
                .andExpect(jsonPath("$.cnpj").value(cnpj))
                .andExpect(jsonPath("$.userId").value(owner.getId().toString()))
                .andExpect(jsonPath("$.primaryCompany").value(true));
    }

    @Test
    void shouldReturnNotFoundWhenGettingCompanyOwnedByAnotherUser() throws Exception {
        User owner = createUser();
        User anotherUser = createUser();
        Company company = companies.saveAndFlush(new Company(
                "Empresa Privada",
                null,
                BusinessType.COMERCIO,
                null,
                true,
                owner));

        mockMvc.perform(get(
                                "/api/users/{userId}/companies/{companyId}",
                                anotherUser.getId(),
                                company.getId())
                        .with(authenticatedAs(anotherUser)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value(
                        "Company not found for user: " + company.getId()));
    }
}
