package com.savesphere.budget.repository;

import com.savesphere.budget.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    // Retrieves all the budgets belonging to a user
    List<Budget> findAllByUser_Id(Long userId);

    List<Budget> findAllByUser_IdOrderByBudgetMonthDesc(Long userId);

    // Retrieve a specific budget belonging to a user
    Optional<Budget> findByIdAndUser_Id(
            Long id,
            Long userId);

    // Retrieve budgets for a specific month
    List<Budget> findAllByUser_IdAndBudgetMonth(
            Long userId,
            LocalDate budgetMonth);

    // Retrieve budgets for a specific category
    List<Budget> findByUser_IdAndCategory_Id(
            Long userId,
            Long categoryId);

    // Check whether a budget already exists
    boolean existsByUser_IdAndCategory_IdAndBudgetMonth(
            Long userId,
            Long categoryId,
            LocalDate budgetMonth
    );

    boolean existsByUser_IdAndCategory_IdAndBudgetMonthAndIdNot(
            Long userId,
            Long categoryId,
            LocalDate budgetMonth,
            Long id
    );


}
