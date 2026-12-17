package com.savesphere.budget.controller;

import com.savesphere.budget.dto.BudgetRequest;
import com.savesphere.budget.dto.BudgetResponse;
import com.savesphere.budget.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @PostMapping
    public ResponseEntity<BudgetResponse> createBudget(
            @Valid @RequestBody BudgetRequest request,
            Authentication authentication
            ) {
        BudgetResponse response = budgetService.createBudget(
                request, authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    private ResponseEntity<List<BudgetResponse>> getBudget(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                budgetService.getAllBudgets(authentication.getName()));


    }

    @GetMapping("/{id}")
    private ResponseEntity<BudgetResponse> getBudgetById(
            @PathVariable Long id,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                budgetService.getBudget(id, authentication.getName())
        );
    }

    @GetMapping("/month/{budgetMonth}")
    public ResponseEntity<List<BudgetResponse>> getBudgetsByMonth(
            @PathVariable
            @DateTimeFormat(iso=DateTimeFormat.ISO.DATE)
            LocalDate budgetMonth,
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                budgetService.getBudgetsByMonth(
                        budgetMonth,
                        authentication.getName()
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<BudgetResponse> updateBudget(
            @PathVariable Long id,
            @Valid @RequestBody BudgetRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                budgetService.updateBudget(
                        id,
                        request,
                        authentication.getName()
                )
        );
    }

    @DeleteMapping("/{id}")
    private ResponseEntity<Void> deleteBudget(
            @PathVariable Long id,
            Authentication authentication
    ) {
        budgetService.deleteBudget(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }
}

