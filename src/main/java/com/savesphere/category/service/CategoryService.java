package com.savesphere.category.service;

import com.savesphere.category.dto.CategoryRequest;
import com.savesphere.category.dto.CategoryResponse;
import com.savesphere.category.entity.Category;
import com.savesphere.category.repository.CategoryRepository;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryResponse  createCategory(
            CategoryRequest request,
            String email
    ){
        User user = findUser(email);

        String categoryName = request.categoryName().trim();

        boolean exists = categoryRepository
                .existsByUser_IdAndCategoryNameIgnoreCaseAndType(
                        user.getId(),
                        categoryName,
                        request.type()
                );

        if(exists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have a category with this name and type"
            );
        }

            Category category = new Category();
            category.setUser(user);
            category.setCategoryName(categoryName);
            category.setType(request.type());

            return toResponse(categoryRepository.save(category));
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories(String email) {
        User user = findUser(email);

        return categoryRepository.findAllVisibleToUser(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategory(Long id, String email) {
        User user = findUser(email);

        Category category = categoryRepository
                .findVisibleCategory(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"
                ));
        return toResponse(category);
    }

    public CategoryResponse updateCategory(
            Long id,
            CategoryRequest request,
            String email
    ) {
        User user = findUser(email);

        Category category = categoryRepository
                .findByIdAndUser_Id(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Personal category not found"
                ));

        String categoryName = request.categoryName().trim();

        boolean duplicate = categoryRepository
                .existsByUser_IdAndCategoryNameIgnoreCaseAndTypeAndIdNot(
                        user.getId(),
                        categoryName,
                        request.type(),
                         id
                );

        if(duplicate) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "You already have a category with this name and type"
            );
        }

            category.setCategoryName(categoryName);
            category.setType(request.type());

            return toResponse(categoryRepository.save(category));
        }

        public void deleteCategory(Long id, String email) {
            User user = findUser(email);

            Category category = categoryRepository
                    .findByIdAndUser_Id(id, user.getId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Personal category not found"
                    ));

            categoryRepository.delete(category);
        }

        private User findUser(String email) {
            return userRepository.findByEmailIgnoreCase(email)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "User not found"
                    ));
        }

private CategoryResponse toResponse(Category category) {
            return new CategoryResponse(
                    category.getId(),
                    category.getCategoryName(),
                    category.getType(),
                    category.getUser() == null
            );
        }




}
