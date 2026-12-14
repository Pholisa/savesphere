package com.savesphere.expense.controller;

import com.savesphere.expense.dto.ExpenseRequest;
import com.savesphere.expense.dto.ExpenseResponse;
import com.savesphere.expense.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expense")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(
            @Valid @RequestBody ExpenseRequest request,
            Authentication authentication
            ) {
        ExpenseResponse response = expenseService.createExpense(
                request,
                authentication.getName()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<ExpenseResponse>> getAllExpenses (
            Authentication authentication
    ) {
        return ResponseEntity.ok( expenseService.getAllExpenses(
                authentication.getName())
        );

    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponse>  getExpense(
            @PathVariable Long id,
            Authentication authentication
    )   {
        return ResponseEntity.ok( expenseService.getExpense(
                id,
                authentication.getName()
        ));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @PathVariable Long id,
            @Valid @RequestBody ExpenseRequest request,
            Authentication authentication
    ) {

        return ResponseEntity.ok(expenseService.updateExpense(
                id,
                request,
                authentication.getName())
        );

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void>  deleteExpense(
            @PathVariable Long id,
            Authentication authentication
    ) {
        expenseService.deleteExpense(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }
}
