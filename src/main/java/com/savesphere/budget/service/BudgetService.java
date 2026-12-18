package com.savesphere.budget.service;

import com.savesphere.budget.dto.BudgetRequest;
import com.savesphere.budget.dto.BudgetResponse;
import com.savesphere.budget.entity.Budget;
import com.savesphere.budget.repository.BudgetRepository;
import com.savesphere.category.entity.Category;
import com.savesphere.category.enums.CategoryType;
import com.savesphere.category.repository.CategoryRepository;
import com.savesphere.user.entity.User;
import com.savesphere.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Transactional
    public BudgetResponse createBudget(
            BudgetRequest request,
            String email
    ) {
        User user = findUser(email);

        Category category = findExpenseCategory(
                request.categoryId(),
                user.getId()
        );

        validateBudgetMonth(request.budgetMonth());

        boolean exists = budgetRepository
                .existsByUser_IdAndCategory_IdAndBudgetMonth(
                        user.getId(),
                        category.getId(),
                        request.budgetMonth()
                );

        if (exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have a budget for this category and month"
            );
        }

        Budget budget = new Budget();
        budget.setUser(user);
        budget.setCategory(category);
        budget.setAmount(request.amount());
        budget.setBudgetMonth(request.budgetMonth());

        return toResponse(budgetRepository.save(budget));

    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> getAllBudgets(String email) {

        User user = findUser(email);

        return budgetRepository
                .findAllByUser_IdOrderByBudgetMonthDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public BudgetResponse getBudget(Long id, String email) {

        User user = findUser(email);

        Budget budget = findUserBudget(id, user.getId());

        return toResponse(budget);
    }

    @Transactional(readOnly = true)
    public List<BudgetResponse> getBudgetsByMonth(
            LocalDate budgetMonth,
            String email
    ) {

        User user = findUser(email);

        validateBudgetMonth(budgetMonth);

        return budgetRepository
                .findAllByUser_IdAndBudgetMonth(
                        user.getId(),
                        budgetMonth
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public BudgetResponse updateBudget(
            Long id,
            BudgetRequest request,
            String email
    ) {

        User user = findUser(email);

        Budget budget = findUserBudget(id, user.getId());

        Category category = findExpenseCategory(
                request.categoryId(),
                user.getId()
        );

        validateBudgetMonth(request.budgetMonth());

        boolean duplicate = budgetRepository
                .existsByUser_IdAndCategory_IdAndBudgetMonthAndIdNot(
                        user.getId(),
                        category.getId(),
                        request.budgetMonth(),
                        id
                );

        if (duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have a budget for this category and month"
            );
        }

        budget.setCategory(category);
        budget.setAmount(request.amount());
        budget.setBudgetMonth(request.budgetMonth());

        return toResponse(budgetRepository.save(budget));
    }

    public void deleteBudget(Long id, String email) {

        User user = findUser(email);

        Budget budget = findUserBudget(id, user.getId());

        budgetRepository.delete(budget);
    }

    private User findUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private Budget findUserBudget(Long id, Long userId) {
        return budgetRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Budget not found"
                ));
    }

    private Category findExpenseCategory(
            Long categoryId,
            Long userId
    ) {
        Category category = categoryRepository
                .findVisibleCategory(categoryId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        if(category.getType() != CategoryType.EXPENSE) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only expense categories can be assigned to budgets"
            );
        }
        return category;
    }

    private void validateBudgetMonth(LocalDate budgetMonth) {
        if(budgetMonth.getDayOfMonth() != 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Budget month must be the first day of the month"
            );
        }
    }

    private BudgetResponse toResponse(Budget budget) {

        Category category = budget.getCategory();

        return new BudgetResponse(
                budget.getId(),
                budget.getAmount(),
                budget.getBudgetMonth(),
                category.getId(),
                category.getCategoryName()
        );
    }
}
