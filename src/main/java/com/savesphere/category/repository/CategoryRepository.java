package com.savesphere.category.repository;

import com.savesphere.category.entity.Category;
import com.savesphere.category.enums.CategoryType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    @Query("""
            SELECT c FROM Category c
            WHERE c.user IS NULL OR c.user.id = :userId
            ORDER BY c.type, c.categoryName
            """)
    List<Category> findAllVisibleToUser(@Param("userId") Long userId);

    @Query("""
            SELECT c FROM Category c
            WHERE c.id = :categoryId
            AND (c.user IS NULL OR c.user.id = :userId)
            """)
    Optional<Category> findVisibleCategory(
            @Param("categoryId") Long categoryId,
            @Param("userId") Long userId
    );

    Optional<Category> findByIdAndUser_Id(Long id, Long userId);

    boolean existsByUser_IdAndCategoryNameIgnoreCaseAndType(
            Long userId,
            String categoryName,
            CategoryType type
    );

    boolean existsByUser_IdAndCategoryNameIgnoreCaseAndTypeAndIdNot(
            Long userId,
            String categoryName,
            CategoryType type,
            Long id
    );
}
