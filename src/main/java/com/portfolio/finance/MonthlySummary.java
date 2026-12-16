package com.portfolio.finance;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.TreeMap;
import java.util.Map;
public record MonthlySummary(BigDecimal income, BigDecimal expenses, BigDecimal balance, Map<String, BigDecimal> expenseByCategory) {
    public static MonthlySummary from(Collection<Transaction> transactions) {
        BigDecimal income = new BigDecimal("0.00"), expenses = new BigDecimal("0.00");
        Map<String,BigDecimal> categories = new TreeMap<>();
        for (var transaction : transactions) {
            if (transaction.kind().equals("INCOME")) income = income.add(transaction.amount());
            else {
                expenses = expenses.add(transaction.amount());
                categories.merge(transaction.category(), transaction.amount(), BigDecimal::add);
            }
        }
        return new MonthlySummary(income, expenses, income.subtract(expenses), Map.copyOf(categories));
    }
}
