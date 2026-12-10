package com.savesphere.income.repository;

import com.savesphere.income.entity.Income;
import com.savesphere.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface IncomeRepository extends JpaRepository<Income, Long> {

    List<Income> findAllByUser_IdOrderByIncomeDateDesc(Long userId);

    Optional<Income> findByIdAndUser_Id(Long id, Long userId);

    Long user(User user);
}
