package com.aditya.finance.dashboard;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import com.aditya.finance.transaction.entity.Transaction;

public class DashboardSummary {

    private final YearMonth month;
    private final BigDecimal incomeTotal;
    private final BigDecimal expenseTotal;
    private final BigDecimal netTotal;
    private final List<CategoryBudgetSummary> categoryBudgets;
    private final List<Transaction> recentTransactions;
    private final List<String> categoryChartLabels;
    private final List<BigDecimal> categoryChartValues;

    public DashboardSummary(YearMonth month, BigDecimal incomeTotal,
            BigDecimal expenseTotal, List<CategoryBudgetSummary> categoryBudgets,
            List<Transaction> recentTransactions) {
        this.month = month;
        this.incomeTotal = incomeTotal;
        this.expenseTotal = expenseTotal;
        this.netTotal = incomeTotal.subtract(expenseTotal);
        this.categoryBudgets = List.copyOf(categoryBudgets);
        this.recentTransactions = List.copyOf(recentTransactions);
        this.categoryChartLabels = categoryBudgets.stream()
                .filter(row -> row.getSpentAmount().signum() > 0)
                .map(CategoryBudgetSummary::getCategoryName).toList();
        this.categoryChartValues = categoryBudgets.stream()
                .filter(row -> row.getSpentAmount().signum() > 0)
                .map(CategoryBudgetSummary::getSpentAmount).toList();
    }

    public YearMonth getMonth() { return month; }
    public BigDecimal getIncomeTotal() { return incomeTotal; }
    public BigDecimal getExpenseTotal() { return expenseTotal; }
    public BigDecimal getNetTotal() { return netTotal; }
    public List<CategoryBudgetSummary> getCategoryBudgets() { return categoryBudgets; }
    public List<Transaction> getRecentTransactions() { return recentTransactions; }
    public List<String> getCategoryChartLabels() { return categoryChartLabels; }
    public List<BigDecimal> getCategoryChartValues() { return categoryChartValues; }
}
