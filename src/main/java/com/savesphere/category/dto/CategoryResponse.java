package com.savesphere.category.dto;

import com.savesphere.category.enums.CategoryType;

public record CategoryResponse (
        Long id,
        String categoryName,
        CategoryType type,
        boolean systemCategory
){
}
