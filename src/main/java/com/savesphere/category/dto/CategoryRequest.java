package com.savesphere.category.dto;

import com.savesphere.category.enums.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest (

    @NotBlank(message = "Category name is required")
    @Size(max = 100, message = "Category name cannot exceed 100 characters")
    String categoryName,

    @NotNull(message = "Category type is required")
    CategoryType type
){}
