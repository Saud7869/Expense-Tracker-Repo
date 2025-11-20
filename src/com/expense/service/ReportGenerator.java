package com.expense.service;

import com.expense.model.ReportSummary;
import com.expense.model.Transaction;
import com.expense.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ReportGenerator {

    private final TransactionManager transactionManager;

    public ReportGenerator(TransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public List<ReportSummary> buildPeriodReports(LocalDate date) {
        List<ReportSummary> summaries = new ArrayList<>();

        summaries.add(buildDailyReport(date));
        summaries.add(buildMonthlyReport(date));
        summaries.add(buildYearlyReport(date));

        return summaries;
    }

    private ReportSummary buildDailyReport(LocalDate date) {
        return buildSummary("Daily", date, date);
    }

    private ReportSummary buildMonthlyReport(LocalDate date) {
        YearMonth yearMonth = YearMonth.of(date.getYear(), date.getMonth());
        LocalDate start = yearMonth.atDay(1);
        LocalDate end = yearMonth.atEndOfMonth();
        return buildSummary("Monthly", start, end);
    }

    private ReportSummary buildYearlyReport(LocalDate date) {
        LocalDate start = LocalDate.of(date.getYear(), 1, 1);
        LocalDate end = LocalDate.of(date.getYear(), 12, 31);
        return buildSummary("Yearly", start, end);
    }

    private ReportSummary buildSummary(String label, LocalDate start, LocalDate end) {
        List<Transaction> filtered = transactionManager.filterByDateRange(start, end);
        Map<TransactionType, BigDecimal> totals = new EnumMap<>(TransactionType.class);
        totals.put(TransactionType.INCOME, BigDecimal.ZERO);
        totals.put(TransactionType.EXPENSE, BigDecimal.ZERO);

        for (Transaction transaction : filtered) {
            BigDecimal current = totals.get(transaction.getType());
            totals.put(transaction.getType(), current.add(transaction.getAmount()));
        }

        return new ReportSummary(
                label,
                start,
                end,
                totals.get(TransactionType.INCOME),
                totals.get(TransactionType.EXPENSE)
        );
    }
}

