package com.projeto.backend.services;

import com.projeto.backend.dto.CategoryRequest;
import com.projeto.backend.dto.CategoryResponse;
import com.projeto.backend.model.Category;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.model.User;
import com.projeto.backend.repository.CategoryRepository;
import com.projeto.backend.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private User createValidUser(UUID id) {
        User user = new User("11111111111", "Test User", "password123", "test@example.com", "11999999999");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    @Test
    void shouldListAvailableCategories() {
        UUID userId = UUID.randomUUID();
        User user = createValidUser(userId);

        Category cat = new Category("Vendas", Context.COMPANY, CategoryType.STANDARD, null);
        when(categoryRepository.findAvailableCategories(Context.COMPANY, userId)).thenReturn(List.of(cat));

        List<CategoryResponse> responses = categoryService.listAvailableCategories(Context.COMPANY, userId);

        assertEquals(1, responses.size());
        assertEquals("Vendas", responses.getFirst().name());
        verify(categoryRepository).findAvailableCategories(Context.COMPANY, userId);
    }

    @Test
    void shouldCreatePersonalizedCategory() {
        UUID userId = UUID.randomUUID();
        User user = createValidUser(userId);
        CategoryRequest request = new CategoryRequest("Freelance", Context.PERSONAL);

        when(categoryRepository.existsByNameIgnoreCaseAndContextAndUser_Id(
                "Freelance", Context.PERSONAL, userId)).thenReturn(false);
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        when(categoryRepository.save(any(Category.class))).thenAnswer(i -> i.getArgument(0));

        CategoryResponse response = categoryService.createCategory(userId, request);

        assertEquals("Freelance", response.name());
        assertEquals(CategoryType.CUSTOM, response.type());
        assertEquals(userId, response.userId());
    }

    @Test
    void shouldRejectDuplicateCategoryCreation() {
        UUID userId = UUID.randomUUID();
        CategoryRequest request = new CategoryRequest("Freelance", Context.PERSONAL);

        when(categoryRepository.existsByNameIgnoreCaseAndContextAndUser_Id(
                "Freelance", Context.PERSONAL, userId)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> categoryService.createCategory(userId, request));
    }

    @Test
    void shouldUpdateCategory() {
        UUID userId = UUID.randomUUID();
        UUID catId = UUID.randomUUID();
        User user = createValidUser(userId);
        Category category = new Category("Antigo", Context.PERSONAL, CategoryType.CUSTOM, user);
        CategoryRequest request = new CategoryRequest("Novo", Context.PERSONAL);

        when(categoryRepository.findByIdAndUser_Id(catId, userId)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCaseAndContextAndUser_Id(
                "Novo", Context.PERSONAL, userId)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        CategoryResponse response = categoryService.updateCategory(userId, catId, request);

        assertEquals("Novo", response.name());
    }

    @Test
    void shouldRejectDeleteOfSystemOrUnknownCategory() {
        UUID userId = UUID.randomUUID();
        UUID catId = UUID.randomUUID();

        when(categoryRepository.findByIdAndUser_Id(catId, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> categoryService.deleteCategory(userId, catId));
    }

    @Test
    void shouldRejectUpdateWhenCategoryNotFound() {
        UUID userId = UUID.randomUUID();
        UUID catId = UUID.randomUUID();
        CategoryRequest request = new CategoryRequest("Novo", Context.PERSONAL);

        when(categoryRepository.findByIdAndUser_Id(catId, userId)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> categoryService.updateCategory(userId, catId, request));
    }

    @Test
    void shouldRejectUpdateWhenDuplicateCategoryExists() {
        UUID userId = UUID.randomUUID();
        UUID catId = UUID.randomUUID();
        User user = createValidUser(userId);
        Category category = new Category("Antigo", Context.PERSONAL, CategoryType.CUSTOM, user);
        CategoryRequest request = new CategoryRequest("Novo", Context.PERSONAL);

        when(categoryRepository.findByIdAndUser_Id(catId, userId)).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCaseAndContextAndUser_Id(
                "Novo", Context.PERSONAL, userId)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> categoryService.updateCategory(userId, catId, request));
    }

    @Test
    void shouldDeleteCategorySuccessfully() {
        UUID userId = UUID.randomUUID();
        UUID catId = UUID.randomUUID();
        User user = createValidUser(userId);
        Category category = new Category("Freelance", Context.PERSONAL, CategoryType.CUSTOM, user);

        when(categoryRepository.findByIdAndUser_Id(catId, userId)).thenReturn(Optional.of(category));

        categoryService.deleteCategory(userId, catId);

        verify(categoryRepository).delete(category);
    }
}