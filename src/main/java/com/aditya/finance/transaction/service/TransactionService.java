package com.aditya.finance.transaction.service;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.aditya.finance.category.entity.Category;
import com.aditya.finance.category.repository.CategoryRepository;

import com.aditya.finance.transaction.dto.TransactionRequest;
import com.aditya.finance.transaction.entity.Transaction;
import com.aditya.finance.transaction.repository.TransactionRepository;

import com.aditya.finance.user.entity.User;
import com.aditya.finance.user.repository.UserRepository;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            CategoryRepository categoryRepository,
            UserRepository userRepository) {

        this.transactionRepository = transactionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    // Identify authenticated user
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

    // Validate selected category
    private Category validateCategory(
            TransactionRequest request,
            User user) {

        Category category = categoryRepository
                .findByIdAndUserId(
                        request.getCategoryId(),
                        user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid category"));

        if (category.getType() != request.getType()) {

            throw new IllegalArgumentException(
                    "Category type does not match transaction type");
        }

        return category;
    }

    // Create transaction
    @Transactional
    public Transaction createTransaction(
            TransactionRequest request) {
    	
    	validateTransactionRequest(request);
        User user = getCurrentUser();

        Category category = validateCategory(request, user);

        Transaction transaction = new Transaction();

        transaction.setAmount(request.getAmount());
        transaction.setDate(request.getDate());
        transaction.setDescription(request.getDescription());
        transaction.setType(request.getType());

        transaction.setUser(user);
        transaction.setCategory(category);

        return transactionRepository.save(transaction);
    }

    // View my transactions
    @Transactional(readOnly = true)
    public List<Transaction> getMyTransactions() {

        User user = getCurrentUser();

        return transactionRepository
                .findByUserIdOrderByDateDesc(
                        user.getId());
    }

    // Get a single transaction
    @Transactional(readOnly = true)
    public Transaction getMyTransaction(Long transactionId) {

        User user = getCurrentUser();

        return transactionRepository
                .findByIdAndUserId(
                        transactionId,
                        user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Transaction not found"));
    }

    // Update transaction
    @Transactional
    public void updateTransaction(
            Long transactionId,
            TransactionRequest request) {
    	
    	validateTransactionRequest(request);
        User user = getCurrentUser();

        Transaction transaction = transactionRepository
                .findByIdAndUserId(
                        transactionId,
                        user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Transaction not found"));

        Category category = validateCategory(request, user);

        transaction.setAmount(request.getAmount());
        transaction.setDate(request.getDate());
        transaction.setDescription(request.getDescription());
        transaction.setType(request.getType());
        transaction.setCategory(category);
    }

    // Delete transaction
    @Transactional
    public void deleteTransaction(Long transactionId) {

        User user = getCurrentUser();

        Transaction transaction = transactionRepository
                .findByIdAndUserId(
                        transactionId,
                        user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Transaction not found"));

        transactionRepository.delete(transaction);
    }
    private void validateTransactionRequest(
            TransactionRequest request) {

        if (request == null
                || request.getAmount() == null
                || request.getAmount().signum() <= 0
                || request.getDate() == null
                || request.getType() == null
                || request.getCategoryId() == null) {

            throw new IllegalArgumentException(
                    "Invalid transaction details");
        }
    }
}