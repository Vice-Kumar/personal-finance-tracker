package com.aditya.finance.category.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aditya.finance.category.entity.Category;
import com.aditya.finance.transaction.enums.TransactionType;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    List<Category> findByUserId(Long userId);

    List<Category> findByUserIdAndType(
            Long userId, TransactionType type);

    Optional<Category> findByIdAndUserId(
            Long categoryId,
            Long userId
    );

    boolean existsByNameIgnoreCaseAndTypeAndUserId(
            String name,
            TransactionType type,
            Long userId
    );
    
    boolean existsByNameIgnoreCaseAndTypeAndUserIdAndIdNot(
            String name,
            TransactionType type,
            Long userId,
            Long categoryId
    );
}