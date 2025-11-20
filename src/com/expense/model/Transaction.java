package com.expense.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Immutable record representing a single transaction item.
 */
public class Transaction {

    private final TransactionType type;
    private final String category;
    private final BigDecimal amount;
    private final LocalDate date;
    private final String notes;

    public Transaction(TransactionType type,
                       String category,
                       BigDecimal amount,
                       LocalDate date,
                       String notes) {
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.notes = notes;
    }

    public TransactionType getType() {
        return type;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getNotes() {
        return notes;
    }
}

