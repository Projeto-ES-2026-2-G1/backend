package com.projeto.backend.controller;

import com.projeto.backend.common.logging.aspect.Loggable;
import com.projeto.backend.dto.CategoryRequest;
import com.projeto.backend.dto.CategoryResponse;
import com.projeto.backend.model.Context;
import com.projeto.backend.services.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}/categories")
@Tag(name = "Categories", description = "Gerenciamento de categorias financeiras")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    @Loggable
    @Operation(summary = "Lista as categorias disponíveis (Padrão do sistema + Personalizadas do usuário)")
    public ResponseEntity<List<CategoryResponse>> listCategories(
            @PathVariable UUID userId,
            @RequestParam Context context) {
        return ResponseEntity.ok(categoryService.listAvailableCategories(context, userId));
    }

    @PostMapping
    @Loggable
    @Operation(summary = "Cria uma nova categoria personalizada para o usuário")
    public ResponseEntity<CategoryResponse> createCategory(
            @PathVariable UUID userId,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(categoryService.createCategory(userId, request));
    }

    @PutMapping("/{categoryId}")
    @Loggable
    @Operation(summary = "Atualiza uma categoria personalizada do usuário")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable UUID userId,
            @PathVariable UUID categoryId,
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(categoryService.updateCategory(userId, categoryId, request));
    }

    @DeleteMapping("/{categoryId}")
    @Loggable
    @Operation(summary = "Exclui uma categoria personalizada do usuário")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable UUID userId,
            @PathVariable UUID categoryId) {
        categoryService.deleteCategory(userId, categoryId);
        return ResponseEntity.noContent().build();
    }
}