package com.projeto.backend.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CategoryTypeTest {

    @Test
    void containsStandardAndCustomTypes() {
        assertThat(CategoryType.values()).containsExactly(CategoryType.STANDARD, CategoryType.CUSTOM);
    }
}
