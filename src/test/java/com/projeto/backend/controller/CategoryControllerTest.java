package com.projeto.backend.controller;

import com.projeto.backend.dto.CategoryRequest;
import com.projeto.backend.dto.CategoryResponse;
import com.projeto.backend.exception.ApiExceptionHandler;
import com.projeto.backend.model.CategoryType;
import com.projeto.backend.model.Context;
import com.projeto.backend.services.CategoryService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CategoryController.class)
@Import(ApiExceptionHandler.class)
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CategoryService categoryService;

    @Test
    void shouldListCategories() throws Exception {
        UUID userId = UUID.randomUUID();
        when(categoryService.listAvailableCategories(Context.PERSONAL, userId))
                .thenReturn(List.of(new CategoryResponse(
                        UUID.randomUUID(), "Alimentação", Context.PERSONAL, CategoryType.STANDARD, null)));

        mockMvc.perform(get("/api/users/{userId}/categories", userId)
                        .param("context", "PERSONAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alimentação"))
                .andExpect(jsonPath("$[0].type").value("STANDARD"));
    }

    @Test
    void shouldCreateCategory() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID catId = UUID.randomUUID();
        when(categoryService.createCategory(eq(userId), any(CategoryRequest.class)))
                .thenReturn(new CategoryResponse(catId, "Nova", Context.COMPANY, CategoryType.CUSTOM, userId));

        mockMvc.perform(post("/api/users/{userId}/categories", userId)
                        .contentType("application/json")
                        .content("{\"name\":\"Nova\", \"context\":\"COMPANY\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Nova"));
    }

    @Test
    void shouldReturnBadRequestWhenNameIsBlank() throws Exception {
        UUID userId = UUID.randomUUID();
        mockMvc.perform(post("/api/users/{userId}/categories", userId)
                        .contentType("application/json")
                        .content("{\"name\":\"\", \"context\":\"PERSONAL\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldUpdateCategory() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID catId = UUID.randomUUID();
        when(categoryService.updateCategory(eq(userId), eq(catId), any(CategoryRequest.class)))
                .thenReturn(new CategoryResponse(catId, "Editada", Context.PERSONAL, CategoryType.CUSTOM, userId));

        mockMvc.perform(put("/api/users/{userId}/categories/{categoryId}", userId, catId)
                        .contentType("application/json")
                        .content("{\"name\":\"Editada\", \"context\":\"PERSONAL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Editada"));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingPadraoCategory() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID catId = UUID.randomUUID();
        when(categoryService.updateCategory(eq(userId), eq(catId), any(CategoryRequest.class)))
                .thenThrow(new EntityNotFoundException("Not found"));

        mockMvc.perform(put("/api/users/{userId}/categories/{categoryId}", userId, catId)
                        .contentType("application/json")
                        .content("{\"name\":\"Editada\", \"context\":\"PERSONAL\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldDeleteCategory() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID catId = UUID.randomUUID();

        mockMvc.perform(delete("/api/users/{userId}/categories/{categoryId}", userId, catId))
                .andExpect(status().isNoContent());

        verify(categoryService).deleteCategory(userId, catId);
    }
}