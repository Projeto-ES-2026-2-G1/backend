package com.projeto.backend.repository;

import com.projeto.backend.AbstractIntegrationTest;
import com.projeto.backend.model.Category;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CategoryRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        user1 = userRepository.saveAndFlush(new User("11111111111", "User 1", "hash", "user1@ex.com", null));
        user2 = userRepository.saveAndFlush(new User("22222222222", "User 2", "hash", "user2@ex.com", null));

        categoryRepository.saveAndFlush(new Category("Padrao Pessoal", Context.PERSONAL, CategoryType.STANDARD, null));
        categoryRepository.saveAndFlush(new Category("Padrao Empresa", Context.COMPANY, CategoryType.STANDARD, null));

        categoryRepository.saveAndFlush(new Category("Personalizada U1", Context.PERSONAL, CategoryType.CUSTOM, user1));
        categoryRepository.saveAndFlush(new Category("Personalizada U2", Context.PERSONAL, CategoryType.CUSTOM, user2));
    }

    @Test
    void shouldFindAvailableCategoriesForUserAndContext() {
        List<Category> categories = categoryRepository.findAvailableCategories(Context.PERSONAL, user1.getId());

        boolean hasPadrao = categories.stream().anyMatch(c -> c.getType() == CategoryType.STANDARD);
        boolean hasCustomUser1 = categories.stream().anyMatch(c -> c.getName().equals("Personalizada U1"));
        boolean hasCustomUser2 = categories.stream().anyMatch(c -> c.getName().equals("Personalizada U2"));
        boolean hasEmpresa = categories.stream().anyMatch(c -> c.getContext() == Context.COMPANY);

        assertTrue(hasPadrao);
        assertTrue(hasCustomUser1);
        assertFalse(hasCustomUser2);
        assertFalse(hasEmpresa);
    }

    @Test
    void shouldFindCategoryByIdAndUserId() {
        Category custom = categoryRepository.saveAndFlush(
                new Category("Teste", Context.PERSONAL, CategoryType.CUSTOM, user1));

        Optional<Category> found = categoryRepository.findByIdAndUser_Id(custom.getId(), user1.getId());
        Optional<Category> notFound = categoryRepository.findByIdAndUser_Id(custom.getId(), user2.getId());

        assertTrue(found.isPresent());
        assertTrue(notFound.isEmpty());
    }

    @Test
    void shouldCheckIfExistsByNameIgnoreCaseAndContextAndUserId() {
        categoryRepository.saveAndFlush(new Category("Viagens", Context.PERSONAL, CategoryType.CUSTOM, user1));

        assertTrue(categoryRepository.existsByNameIgnoreCaseAndContextAndUser_Id(
                "viagens", Context.PERSONAL, user1.getId()));
        assertFalse(categoryRepository.existsByNameIgnoreCaseAndContextAndUser_Id(
                "Viagens", Context.COMPANY, user1.getId()));
        assertFalse(categoryRepository.existsByNameIgnoreCaseAndContextAndUser_Id(
                "Viagens", Context.PERSONAL, user2.getId()));
    }
}