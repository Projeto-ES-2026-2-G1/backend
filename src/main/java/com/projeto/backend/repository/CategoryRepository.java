package com.projeto.backend.repository;

import com.projeto.backend.model.Category;
import com.projeto.backend.model.Context;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    @Query("SELECT c FROM Category c WHERE c.context = :context "
            + "AND (c.user.id = :userId OR c.user IS NULL) "
            + "ORDER BY c.type ASC, c.name ASC")
    List<Category> findAvailableCategories(@Param("context") Context context, @Param("userId") UUID userId);

    Optional<Category> findByIdAndUser_Id(UUID id, UUID userId);

    boolean existsByNameIgnoreCaseAndContextAndUser_Id(String name, Context context, UUID userId);
}