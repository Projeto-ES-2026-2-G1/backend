package com.projeto.backend.services;

import com.projeto.backend.dto.CategoryRequest;
import com.projeto.backend.dto.CategoryResponse;
import com.projeto.backend.model.Context;
import java.util.List;
import java.util.UUID;

public interface CategoryService {

    List<CategoryResponse> listAvailableCategories(Context context, UUID userId);

    CategoryResponse createCategory(UUID userId, CategoryRequest request);

    CategoryResponse updateCategory(UUID userId, UUID categoryId, CategoryRequest request);

    void deleteCategory(UUID userId, UUID categoryId);
}