package com.expense.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReportSummary {

    private final String label;
    private final LocalDate fromDate;
    private final LocalDate toDate;
    private final BigDecimal totalIncome;
    private final BigDecimal totalExpense;

    public ReportSummary(String label,
                         LocalDate fromDate,
                         LocalDate toDate,
                         BigDecimal totalIncome,
                         BigDecimal totalExpense) {
        this.label = label;
        this.fromDate = fromDate;
        this.toDate = toDate;
        this.totalIncome = totalIncome;
        this.totalExpense = totalExpense;
    }

    public String getLabel() {
        return label;
    }

    public LocalDate getFromDate() {
        return fromDate;
    }

    public LocalDate getToDate() {
        return toDate;
    }

    public BigDecimal getTotalIncome() {
        return totalIncome;
    }

    public BigDecimal getTotalExpense() {
        return totalExpense;
    }

    public BigDecimal getNet() {
        return totalIncome.subtract(totalExpense);
    }
}

