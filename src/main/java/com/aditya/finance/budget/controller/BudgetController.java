package com.aditya.finance.budget.controller;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.aditya.finance.budget.service.BudgetService;

@Controller
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping("/budgets")
    public String saveBudget(@RequestParam Long categoryId,
            @RequestParam BigDecimal amount, @RequestParam String month,
            RedirectAttributes redirectAttributes) {
        YearMonth selectedMonth = parseMonth(month);
        try {
            budgetService.saveBudget(categoryId, amount, selectedMonth);
            redirectAttributes.addFlashAttribute("budgetMessage", "Budget saved.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("budgetError", ex.getMessage());
        }
        return "redirect:/dashboard?month=" + selectedMonth;
    }

    @PostMapping("/budgets/{categoryId}/delete")
    public String deleteBudget(@PathVariable Long categoryId,
            @RequestParam String month, RedirectAttributes redirectAttributes) {
        YearMonth selectedMonth = parseMonth(month);
        try {
            budgetService.deleteBudget(categoryId, selectedMonth);
            redirectAttributes.addFlashAttribute("budgetMessage", "Budget removed.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("budgetError", ex.getMessage());
        }
        return "redirect:/dashboard?month=" + selectedMonth;
    }

    private YearMonth parseMonth(String value) {
        try {
            return YearMonth.parse(value);
        } catch (DateTimeParseException | NullPointerException ex) {
            return YearMonth.now();
        }
    }
}
