package com.savesphere.expense.service;

import com.savesphere.category.entity.Category;
import com.savesphere.category.enums.CategoryType;
import com.savesphere.category.repository.CategoryRepository;
import com.savesphere.expense.dto.ExpenseRequest;
import com.savesphere.expense.dto.ExpenseResponse;
import com.savesphere.expense.entity.Expense;
import com.savesphere.expense.repository.ExpenseRepository;
import com.savesphere.user.entity.User;
import com.savesphere.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;


    public ExpenseResponse createExpense(ExpenseRequest request, String email){

        User user = findUser(email);

        Category category = findExpenseCategory(request.categoryId(), user.getId());

        Expense expense = new Expense();
        expense.setUser(user);
        expense.setCategory(category);
        expense.setAmount(request.amount());
        expense.setExpenseDate(request.expenseDate());
        expense.setDescription(normalizeDescription(request.description()));

        return toResponse(expenseRepository.save(expense));
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> getAllExpenses(String email) {

        User user = findUser(email);

        return expenseRepository
                .findAllByUser_IdOrderByExpenseDateDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
}

    @Transactional(readOnly = true)
    public ExpenseResponse getExpense(Long id, String email) {

        User user = findUser(email);

        Expense expense = findUserExpense(id, user.getId());

        return toResponse(expense);
    }

    public ExpenseResponse updateExpense(Long id,
                                         ExpenseRequest request,
                                         String email) {

        User user = findUser(email);

        Expense expense = findUserExpense(id, user.getId());

        Category category = findExpenseCategory(request.categoryId(), user.getId());

        expense.setCategory(category);
        expense.setAmount(request.amount());
        expense.setExpenseDate(request.expenseDate());
        expense.setDescription(normalizeDescription(request.description()));

        return toResponse(expenseRepository.save(expense));
    }

    public void deleteExpense(Long id, String email) {

        User user = findUser(email);

        Expense expense = findUserExpense(id, user.getId());

        expenseRepository.delete(expense);
    }

    private User findUser(String email) {

        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private Expense findUserExpense(Long id, Long userId) {

        return expenseRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Expense not found"
                ));
    }

    private Category findExpenseCategory(Long categoryId, Long userId){

        if(categoryId == null) {
            return null;
        }

        Category category = categoryRepository
                .findVisibleCategory(categoryId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Expense category not found."
                ));

        if(category.getType() != CategoryType.EXPENSE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only expense categories can be assigned to expense records."
            );
        }

        return category;
    }

    private String normalizeDescription(String description) {

        if(description == null || description.isBlank()) {
            return null;
        }

        return description.trim();
    }

    private ExpenseResponse toResponse(Expense expense) {

        Category category = expense.getCategory();

        return new ExpenseResponse (
                expense.getId(),
                expense.getAmount(),
                expense.getExpenseDate(),
                expense.getDescription(),
                category != null ? category.getId() : null,
                category != null ? category.getCategoryName() : null
        );

    }


}
