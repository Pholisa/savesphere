package com.savesphere.budget.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetRequest (

        @NotNull(message = "Budget amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greate than zero" )
        @Digits(integer = 10, fraction = 2,
              message = "Amounts must have up to 10 digits and two decimals")
        BigDecimal amount,

        @NotNull(message = "Budget month required")
        LocalDate budgetMonth,

        @NotNull(message = "Category is required")
        Long categoryId
){
}
