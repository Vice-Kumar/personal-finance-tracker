package com.aditya.finance.transaction.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;


import org.springframework.data.jpa.repository.JpaRepository;

import com.aditya.finance.transaction.entity.Transaction;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

	@EntityGraph(attributePaths = {"category"})
	List<Transaction> findByUserIdOrderByDateDesc(Long userId);

	@EntityGraph(attributePaths = {"category"})
	List<Transaction> findByUserIdAndDateBetweenOrderByDateDesc(
            Long userId, java.time.LocalDate startDate, java.time.LocalDate endDate);

    
	@EntityGraph(attributePaths = {"category"})
	Optional<Transaction> findByIdAndUserId(
            Long transactionId,
            Long userId
    );

	@EntityGraph(attributePaths = {"category"})
	boolean existsByCategoryId(Long categoryId);
}