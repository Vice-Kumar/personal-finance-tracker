package com.aditya.finance.dashboard;

import java.math.BigDecimal;

public class CategoryBudgetSummary {

    private final Long budgetId;
    private final Long categoryId;
    private final String categoryName;
    private final BigDecimal budgetAmount;
    private final BigDecimal spentAmount;
    private final BigDecimal remainingAmount;
    private final int progressPercent;

    public CategoryBudgetSummary(Long budgetId, Long categoryId, String categoryName,
            BigDecimal budgetAmount, BigDecimal spentAmount) {
        this.budgetId = budgetId;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.budgetAmount = budgetAmount;
        this.spentAmount = spentAmount;
        this.remainingAmount = budgetAmount.subtract(spentAmount);
        this.progressPercent = budgetAmount.signum() <= 0 ? 0
                : Math.min(100, spentAmount.multiply(BigDecimal.valueOf(100))
                        .divide(budgetAmount, 0, java.math.RoundingMode.HALF_UP).intValue());
    }

    public Long getBudgetId() { return budgetId; }
    public Long getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public BigDecimal getBudgetAmount() { return budgetAmount; }
    public BigDecimal getSpentAmount() { return spentAmount; }
    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public int getProgressPercent() { return progressPercent; }
    public boolean isBudgeted() { return budgetAmount.signum() > 0; }
    public boolean isOverBudget() { return isBudgeted() && remainingAmount.signum() < 0; }
}
