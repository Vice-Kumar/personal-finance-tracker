package com.aditya.finance.transaction.controller;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import com.aditya.finance.category.service.CategoryService;
import com.aditya.finance.transaction.dto.TransactionRequest;
import com.aditya.finance.transaction.entity.Transaction;
import com.aditya.finance.transaction.enums.TransactionType;
import com.aditya.finance.transaction.service.TransactionService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final CategoryService categoryService;

    public TransactionController(
            TransactionService transactionService,
            CategoryService categoryService) {

        this.transactionService = transactionService;
        this.categoryService = categoryService;
    }

    // Display transactions
    @GetMapping
    public String listTransactions(Model model) {

        model.addAttribute(
                "transactions",
                transactionService.getMyTransactions()
        );

        return "transaction/list";
    }

    // Show create form
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        TransactionRequest request = new TransactionRequest();

        request.setDate(LocalDate.now());
        request.setType(TransactionType.EXPENSE);

        model.addAttribute("transactionRequest", request);

        populateFormData(model);

        return "transaction/form";
    }

    // Create transaction
    @PostMapping
    public String createTransaction(
            @Valid @ModelAttribute("transactionRequest")
            TransactionRequest request,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {

            populateFormData(model);

            return "transaction/form";
        }

        try {

            transactionService.createTransaction(request);

        } catch (IllegalArgumentException ex) {

            bindingResult.reject(
                    "transaction.error",
                    ex.getMessage()
            );

            populateFormData(model);

            return "transaction/form";
        }

        return "redirect:/transactions";
    }

    // Show edit form
    @GetMapping("/{id}/edit")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        Transaction transaction =
                transactionService.getMyTransaction(id);

        TransactionRequest request = new TransactionRequest();

        request.setAmount(transaction.getAmount());
        request.setDate(transaction.getDate());
        request.setDescription(transaction.getDescription());
        request.setType(transaction.getType());
        request.setCategoryId(transaction.getCategory().getId());

        model.addAttribute("transactionRequest", request);
        model.addAttribute("transactionId", id);

        populateFormData(model);

        return "transaction/edit";
    }

    // Update transaction
    @PostMapping("/{id}/edit")
    public String updateTransaction(
            @PathVariable Long id,
            @Valid @ModelAttribute("transactionRequest")
            TransactionRequest request,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("transactionId", id);
            populateFormData(model);
            return "transaction/edit";
        }

        try {
            transactionService.updateTransaction(id, request);
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("transaction.error", ex.getMessage());
            model.addAttribute("transactionId", id);
            populateFormData(model);
            return "transaction/edit";
        }

        return "redirect:/transactions";
    }

    // Delete transaction
    @PostMapping("/{id}/delete")
    public String deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return "redirect:/transactions";
    }

    private void populateFormData(Model model) {
        model.addAttribute("categories", categoryService.getMyCategories());
        model.addAttribute("types", TransactionType.values());
    }
}
