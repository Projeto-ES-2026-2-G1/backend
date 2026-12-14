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
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, UserRepository userRepository) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> listAvailableCategories(Context context, UUID userId) {
        return categoryRepository.findAvailableCategories(context, userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(UUID userId, CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCaseAndContextAndUser_Id(request.name(), request.context(), userId)) {
            throw new IllegalArgumentException("Você já possui uma categoria com este nome neste contexto.");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Usuário não encontrado."));

        Category category = new Category(
                request.name().trim(),
                request.context(),
                CategoryType.CUSTOM,
                user
        );

        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(UUID userId, UUID categoryId, CategoryRequest request) {
        Category category = categoryRepository.findByIdAndUser_Id(categoryId, userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Categoria personalizada não encontrada ou não pertence a você."));

        boolean nameChanged = !category.getName().equalsIgnoreCase(request.name().trim());
        boolean contextChanged = category.getContext() != request.context();

        if ((nameChanged || contextChanged)
                && categoryRepository.existsByNameIgnoreCaseAndContextAndUser_Id(
                request.name(), request.context(), userId)) {
            throw new IllegalArgumentException("Você já possui uma categoria com este nome neste contexto.");
        }

        category.setName(request.name().trim());
        category.setContext(request.context());

        return toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(UUID userId, UUID categoryId) {
        Category category = categoryRepository.findByIdAndUser_Id(categoryId, userId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Categoria personalizada não encontrada ou não pertence a você."));

        categoryRepository.delete(category);
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getContext(),
                category.getType(),
                category.getUser() != null ? category.getUser().getId() : null
        );
    }
}