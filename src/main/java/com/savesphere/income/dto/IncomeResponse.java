package com.savesphere.income.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record IncomeResponse(
        Long id,
        BigDecimal amount,
        LocalDate incomeDate,
        String description,
        Long categoryId,
        String categoryName
) {

}
