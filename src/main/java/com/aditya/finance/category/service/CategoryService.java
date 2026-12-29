package com.aditya.finance.category.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aditya.finance.budget.repository.BudgetRepository;
import com.aditya.finance.category.dto.CategoryRequest;
import com.aditya.finance.category.entity.Category;
import com.aditya.finance.category.repository.CategoryRepository;
import com.aditya.finance.user.entity.User;
import com.aditya.finance.user.repository.UserRepository;
import com.aditya.finance.transaction.repository.TransactionRepository;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactoinRepository;
    private final BudgetRepository budgetRepository;

    public CategoryService(
            CategoryRepository categoryRepository,
            UserRepository userRepository, TransactionRepository transactionRepository,
            BudgetRepository budgetRepository) {

        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.transactoinRepository= transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    // Identify currently logged-in user
    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(
                        authentication.getPrincipal())) {

            throw new IllegalStateException(
                    "User is not authenticated");
        }

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Authenticated user not found"));
    }

    // Create category
    @Transactional
    public Category createCategory(CategoryRequest request) {

        User user = getCurrentUser();

        String categoryName = request.getName().trim();

        if (categoryName.isEmpty()) {
            throw new IllegalArgumentException(
                    "Category name is required");
        }

        if (request.getType() == null) {
            throw new IllegalArgumentException(
                    "Category type is required");
        }

        boolean exists =
                categoryRepository
                    .existsByNameIgnoreCaseAndTypeAndUserId(
                            categoryName,
                            request.getType(),
                            user.getId()
                    );

        if (exists) {
            throw new IllegalArgumentException(
                    "Category already exists");
        }

        Category category = new Category();

        category.setName(categoryName);
        category.setType(request.getType());
        category.setUser(user);

        return categoryRepository.save(category);
    }

    // View categories belonging to current user
    @Transactional(readOnly = true)
    public List<Category> getMyCategories() {

        User user = getCurrentUser();

        return categoryRepository.findByUserId(
                user.getId());
    }

    // Get one category with ownership verification
    @Transactional(readOnly = true)
    public Category getMyCategory(Long categoryId) {

        User user = getCurrentUser();

        return categoryRepository
                .findByIdAndUserId(
                        categoryId,
                        user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Category not found"));
    }
        @Transactional
        public void updateCategory(
                Long categoryId,
                CategoryRequest request) {

            User user = getCurrentUser();

            Category category = categoryRepository
                    .findByIdAndUserId(categoryId, user.getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Category not found"));

            String name = request.getName().trim();

            if (name.isBlank() || request.getType() == null) {
                throw new IllegalArgumentException(
                        "Category name and type are required");
            }

            boolean duplicate = categoryRepository
                    .existsByNameIgnoreCaseAndTypeAndUserIdAndIdNot(
                            name,
                            request.getType(),
                            user.getId(),
                            categoryId
                    );

            if (duplicate) {
                throw new IllegalArgumentException(
                        "Another category with this name already exists");
            }

            category.setName(name);
            category.setType(request.getType());
        }
        
        @Transactional
        public void deleteCategory(Long categoryId) {
            User user = getCurrentUser();

            Category category = categoryRepository
                    .findByIdAndUserId(categoryId, user.getId())
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "Category not found"));

            if (transactoinRepository.existsByCategoryId(categoryId)) {
                throw new IllegalArgumentException(
                        "Cannot delete a category that has transactions");
            }
            if (budgetRepository.existsByCategoryId(categoryId)) {
                throw new IllegalArgumentException(
                        "Remove this category's budgets before deleting it");
            }

            categoryRepository.delete(category);
        }
    
}