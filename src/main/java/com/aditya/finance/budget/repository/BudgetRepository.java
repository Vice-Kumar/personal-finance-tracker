package com.aditya.finance.budget.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aditya.finance.budget.entity.Budget;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserIdAndMonth(Long userId, LocalDate month);

    Optional<Budget> findByUserIdAndCategoryIdAndMonth(
            Long userId, Long categoryId, LocalDate month);

    boolean existsByCategoryId(Long categoryId);
}
