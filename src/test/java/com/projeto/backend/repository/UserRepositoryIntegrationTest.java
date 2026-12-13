package com.projeto.backend.repository;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.User;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryIntegrationTest extends AbstractIntegrationTest {

    // Hash fictício no formato BCrypt: a coluna guarda hash, nunca senha em claro.
    private static final String PASSWORD_HASH = "$2a$10$abcdefghijklmnopqrstuuABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789AB";

    @Autowired
    private UserRepository users;

    private static User validUser() {
        return new User("12345678901", "Maria Silva", PASSWORD_HASH, "maria@example.com", "11999998888");
    }

    @Test
    void shouldPersistAndFindUserById() {
        User saved = users.saveAndFlush(validUser());

        assertNotNull(saved.getId(), "id UUID deveria ter sido gerado");
        assertNotNull(saved.getCreatedAt());
        // @UpdateTimestamp carimba também no insert; o nulo só existiria em linha
        // criada fora da aplicação (ex. script sem a coluna).
        assertNotNull(saved.getUpdatedAt());

        User found = users.findById(saved.getId()).orElseThrow();
        assertEquals("12345678901", found.getDocument());
        assertEquals("maria@example.com", found.getEmail());

        found.setName("Maria Silva Souza");
        User updated = users.saveAndFlush(found);
        assertNotNull(updated.getUpdatedAt());
    }

    @Test
    void shouldFindUserByEmailAndDocument() {
        users.saveAndFlush(validUser());

        assertTrue(users.findByEmail("maria@example.com").isPresent());
        assertTrue(users.findByDocument("12345678901").isPresent());
        assertTrue(users.findByEmail("ausente@example.com").isEmpty());
        assertTrue(users.findByDocument("98765432100").isEmpty());
    }

    @Test
    void shouldFindUserByIdentifierByCpf() {
        User saved = users.saveAndFlush(validUser());

        User found = users.findByIdentifier("12345678901").orElseThrow();

        assertEquals(saved.getId(), found.getId());
    }

    @Test
    void shouldFindUserByIdentifierByCnpj() {
        User company = new User("12345678000190", "Empresa Ltda", PASSWORD_HASH, "empresa@example.com", null);
        User saved = users.saveAndFlush(company);

        User found = users.findByIdentifier("12345678000190").orElseThrow();

        assertEquals(saved.getId(), found.getId());
    }

    @Test
    void shouldFindUserByIdentifierByEmail() {
        User saved = users.saveAndFlush(validUser());

        User found = users.findByIdentifier("maria@example.com").orElseThrow();

        assertEquals(saved.getId(), found.getId());
    }

    @Test
    void shouldReturnEmptyWhenIdentifierIsUnknown() {
        users.saveAndFlush(validUser());

        assertTrue(users.findByIdentifier("98765432100").isEmpty());
        assertTrue(users.findByIdentifier("ausente@example.com").isEmpty());
    }

    @Test
    void shouldRejectDuplicateDocument() {
        users.saveAndFlush(validUser());

        User duplicate = new User("12345678901", "Outro Nome", PASSWORD_HASH, "outro@example.com", null);
        assertThrows(DataIntegrityViolationException.class,
                () -> users.saveAndFlush(duplicate));
    }

    @Test
    void shouldRejectDuplicateEmail() {
        users.saveAndFlush(validUser());

        User duplicate = new User("98765432100", "Outro Nome", PASSWORD_HASH, "maria@example.com", null);
        assertThrows(DataIntegrityViolationException.class,
                () -> users.saveAndFlush(duplicate));
    }

    @Test
    void shouldRejectBlankName() {
        User invalid = validUser();
        invalid.setName("  ");
        assertThrows(ConstraintViolationException.class, () -> users.saveAndFlush(invalid));
    }

    @Test
    void shouldRejectInvalidEmail() {
        User invalid = validUser();
        invalid.setEmail("nao-e-email");
        assertThrows(ConstraintViolationException.class, () -> users.saveAndFlush(invalid));
    }

    @Test
    void shouldRejectMaskedDocument() {
        User invalid = validUser();
        invalid.setDocument("123.456.789-01");
        assertThrows(ConstraintViolationException.class, () -> users.saveAndFlush(invalid));
    }

    @Test
    void shouldPersistUserWithoutPhone() {
        User withoutPhone = new User("98765432100", "João Souza", PASSWORD_HASH, "joao@example.com", null);

        User saved = users.saveAndFlush(withoutPhone);

        assertNotNull(saved.getId());
        assertNull(saved.getPhone());
    }

    @Test
    void shouldPersistMultipleUsersWithoutDocumentAndFindByEmail() {
        User first = new User(null, "Ana Sem Documento", PASSWORD_HASH, "ana.nodoc@example.com", null);
        User second = new User(null, "Bruno Sem Documento", PASSWORD_HASH, "bruno.nodoc@example.com", null);

        User savedFirst = users.saveAndFlush(first);
        User savedSecond = users.saveAndFlush(second);

        assertNull(savedFirst.getDocument());
        assertNull(savedSecond.getDocument());
        assertEquals(savedFirst.getId(), users.findByIdentifier("ana.nodoc@example.com").orElseThrow().getId());
        assertEquals(savedSecond.getId(), users.findByIdentifier("bruno.nodoc@example.com").orElseThrow().getId());
    }
}
