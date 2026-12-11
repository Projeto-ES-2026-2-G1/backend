package com.projeto.backend.model;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CategoryTest {

    @Test
    void shouldCreateCategoryAndSetProperties() {
        User user = new User();
        ReflectionTestUtils.setField(user, "id", UUID.randomUUID());

        Category category = new Category("Viagens", Context.PERSONAL, CategoryType.CUSTOM, user);

        assertNull(category.getId());
        assertEquals("Viagens", category.getName());
        assertEquals(Context.PERSONAL, category.getContext());
        assertEquals(CategoryType.CUSTOM, category.getType());
        assertEquals(user, category.getUser());
    }

    @Test
    void shouldUpdateCategoryProperties() {
        Category category = new Category("Viagens", Context.PERSONAL, CategoryType.CUSTOM, null);

        category.setName("Vendas");
        category.setContext(Context.COMPANY);
        category.setType(CategoryType.STANDARD);

        assertEquals("Vendas", category.getName());
        assertEquals(Context.COMPANY, category.getContext());
        assertEquals(CategoryType.STANDARD, category.getType());
    }
}