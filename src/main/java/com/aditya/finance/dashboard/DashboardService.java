package com.aditya.finance.dashboard;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aditya.finance.budget.entity.Budget;
import com.aditya.finance.budget.repository.BudgetRepository;
import com.aditya.finance.category.entity.Category;
import com.aditya.finance.category.repository.CategoryRepository;
import com.aditya.finance.transaction.entity.Transaction;
import com.aditya.finance.transaction.enums.TransactionType;
import com.aditya.finance.transaction.repository.TransactionRepository;
import com.aditya.finance.user.entity.User;
import com.aditya.finance.user.repository.UserRepository;

@Service
public class DashboardService {

    private static final BigDecimal ZERO = BigDecimal.ZERO;

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;

    public DashboardService(TransactionRepository transactionRepository,
            CategoryRepository categoryRepository, BudgetRepository budgetRepository,
            UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.budgetRepository = budgetRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummary getSummary(YearMonth month) {
        User user = getCurrentUser();
        List<Transaction> transactions = transactionRepository
                .findByUserIdAndDateBetweenOrderByDateDesc(user.getId(),
                        month.atDay(1), month.atEndOfMonth());

        BigDecimal income = ZERO;
        BigDecimal expenses = ZERO;
        Map<Long, BigDecimal> spentByCategory = new HashMap<>();
        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.INCOME) {
                income = income.add(transaction.getAmount());
            } else {
                expenses = expenses.add(transaction.getAmount());
                Long categoryId = transaction.getCategory().getId();
                spentByCategory.merge(categoryId, transaction.getAmount(), BigDecimal::add);
            }
        }

        Map<Long, Budget> budgetByCategory = new HashMap<>();
        for (Budget budget : budgetRepository.findByUserIdAndMonth(user.getId(), month.atDay(1))) {
            budgetByCategory.put(budget.getCategory().getId(), budget);
        }

        List<CategoryBudgetSummary> categorySummaries = new ArrayList<>();
        for (Category category : categoryRepository.findByUserIdAndType(user.getId(), TransactionType.EXPENSE)) {
            Budget budget = budgetByCategory.get(category.getId());
            categorySummaries.add(new CategoryBudgetSummary(
                    budget == null ? null : budget.getId(), category.getId(), category.getName(),
                    budget == null ? ZERO : budget.getAmount(),
                    spentByCategory.getOrDefault(category.getId(), ZERO)));
        }

        return new DashboardSummary(month, income, expenses, categorySummaries,
                transactions.stream().limit(6).toList());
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
