package com.portfolio.finance;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
public record Transaction(Long id, String kind, String category, BigDecimal amount, LocalDate date) {
    public Transaction {
        if (kind == null || !("INCOME".equals(kind) || "EXPENSE".equals(kind)))
            throw new IllegalArgumentException("kind must be INCOME or EXPENSE");
        if (category == null || category.isBlank() || category.strip().length() > 80)
            throw new IllegalArgumentException("category must contain 1–80 characters");
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2
                || amount.compareTo(new BigDecimal("9999999999.99")) > 0)
            throw new IllegalArgumentException("amount must be positive, at most 2 decimal places");
        if (date == null) throw new IllegalArgumentException("date is required");
        amount = amount.setScale(2);
        category = category.strip().toLowerCase(Locale.ROOT);
    }
}
