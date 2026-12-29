package com.aditya.finance.transaction.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aditya.finance.transaction.entity.Transaction;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserIdOrderByDateDesc(Long userId);

    List<Transaction> findByUserIdAndDateBetweenOrderByDateDesc(
            Long userId, java.time.LocalDate startDate, java.time.LocalDate endDate);

    Optional<Transaction> findByIdAndUserId(
            Long transactionId,
            Long userId
    );

    boolean existsByCategoryId(Long categoryId);
}