package com.savesphere.expense.repository;

import com.savesphere.expense.entity.Expense;
import com.savesphere.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findAllByUser_IdOrderByExpenseDateDesc(Long userId);

    Optional<Expense> findByIdAndUser_Id(Long id, Long userId);

    Long User(User user);


}
