package com.savesphere.budget.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetResponse (
        Long id,
        BigDecimal amount,
        LocalDate budgetMonth,
        Long categoryId,
        String categoryName

) {
}
