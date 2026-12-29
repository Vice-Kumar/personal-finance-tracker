package com.aditya.finance.budget.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aditya.finance.budget.entity.Budget;
import com.aditya.finance.budget.repository.BudgetRepository;
import com.aditya.finance.category.entity.Category;
import com.aditya.finance.category.repository.CategoryRepository;
import com.aditya.finance.transaction.enums.TransactionType;
import com.aditya.finance.user.entity.User;
import com.aditya.finance.user.repository.UserRepository;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public BudgetService(BudgetRepository budgetRepository,
            CategoryRepository categoryRepository, UserRepository userRepository) {
        this.budgetRepository = budgetRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Budget> getMyBudgets(YearMonth month) {
        User user = getCurrentUser();
        return budgetRepository.findByUserIdAndMonth(user.getId(), month.atDay(1));
    }

    @Transactional
    public Budget saveBudget(Long categoryId, BigDecimal amount, YearMonth month) {
        if (categoryId == null || amount == null || amount.signum() <= 0 || month == null) {
            throw new IllegalArgumentException("Choose a category, month, and budget greater than zero.");
        }

        User user = getCurrentUser();
        Category category = categoryRepository.findByIdAndUserId(categoryId, user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found."));
        if (category.getType() != TransactionType.EXPENSE) {
            throw new IllegalArgumentException("Budgets can only be set for expense categories.");
        }

        Budget budget = budgetRepository
                .findByUserIdAndCategoryIdAndMonth(user.getId(), categoryId, month.atDay(1))
                .orElseGet(Budget::new);
        budget.setUser(user);
        budget.setCategory(category);
        budget.setMonth(month.atDay(1));
        budget.setAmount(amount);
        return budgetRepository.save(budget);
    }

    @Transactional
    public void deleteBudget(Long categoryId, YearMonth month) {
        User user = getCurrentUser();
        Budget budget = budgetRepository
                .findByUserIdAndCategoryIdAndMonth(user.getId(), categoryId, month.atDay(1))
                .orElseThrow(() -> new IllegalArgumentException("Budget not found."));
        budgetRepository.delete(budget);
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new IllegalStateException("User is not authenticated.");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
    }
}
