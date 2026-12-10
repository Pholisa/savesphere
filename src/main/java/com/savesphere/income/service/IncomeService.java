package com.savesphere.income.service;


import com.savesphere.category.entity.Category;
import com.savesphere.category.enums.CategoryType;
import com.savesphere.category.repository.CategoryRepository;
import com.savesphere.income.dto.IncomeRequest;
import com.savesphere.income.dto.IncomeResponse;
import com.savesphere.income.entity.Income;
import com.savesphere.income.repository.IncomeRepository;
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
public class IncomeService {

    private final IncomeRepository incomeRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public IncomeResponse createIncome(IncomeRequest request, String email) {

        User user = findUser(email);

        Category category = findIncomeCategory(request.categoryId(), user.getId());

        Income income = new Income();
        income.setUser(user);
        income.setCategory(category);
        income.setAmount(request.amount());
        income.setIncomeDate(request.incomeDate());
        income.setDescription(normalizeDescription(request.description()));

        return toResponse(incomeRepository.save(income));
    }

    @Transactional(readOnly = true)
    public List<IncomeResponse> getAllIncome(String email) {

        User user = findUser(email);

        return incomeRepository
                .findAllByUser_IdOrderByIncomeDateDesc(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncomeResponse getIncome(Long id, String email) {

        User user = findUser(email);

        Income income = findUserIncome(id, user.getId());

        return toResponse(income);
    }

    public IncomeResponse updateIncome(
            Long id,
            IncomeRequest request,
            String email
    ) {

        User user = findUser(email);

        Income income = findUserIncome(id, user.getId());

        Category category = findIncomeCategory(request.categoryId(), user.getId());

        income.setCategory(category);
        income.setAmount(request.amount());
        income.setIncomeDate(request.incomeDate());
        income.setDescription(normalizeDescription(request.description()));

        return toResponse(incomeRepository.save(income));
    }

    public void deleteIncome(Long id, String email) {

        User user = findUser(email);

        Income income = findUserIncome(id, user.getId());

        incomeRepository.delete(income);
    }

    private User findUser(String email) {

        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private Income findUserIncome(Long id, Long userId) {

        return incomeRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Income record not found"
                ));
    }

    private Category findIncomeCategory(Long categoryId, Long userId) {

        if(categoryId == null) {
            return null;
        }

        Category category = categoryRepository
                .findVisibleCategory(categoryId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));

        if(category.getType() != CategoryType.INCOME) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only income categories can be assigned to income records"
            );
        }

        return category;
    }

    private String normalizeDescription(String description) {

        if (description == null || description.isBlank())
        {
            return null;
        }

        return description.trim();
    }

    private IncomeResponse toResponse(Income income) {

        Category category = income.getCategory();

        return new IncomeResponse(
                income.getId(),
                income.getAmount(),
                income.getIncomeDate(),
                income.getDescription(),
                category != null ? category.getId() : null,
                category != null ? category.getCategoryName() : null
        );
    }
}
