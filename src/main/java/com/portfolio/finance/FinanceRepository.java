package com.portfolio.finance;
import java.sql.Date;
import java.time.YearMonth;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.support.GeneratedKeyHolder;
@Repository
public class FinanceRepository {
    private final JdbcTemplate jdbc;
    public FinanceRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }
    public Transaction add(Transaction transaction) {
        var key = new GeneratedKeyHolder();
        jdbc.update(connection -> {
            var statement = connection.prepareStatement(
                "INSERT INTO transactions(kind, category, amount, occurred_on) VALUES (?, ?, ?, ?)", new String[]{"id"});
            statement.setString(1, transaction.kind());
            statement.setString(2, transaction.category());
            statement.setBigDecimal(3, transaction.amount());
            statement.setDate(4, Date.valueOf(transaction.date()));
            return statement;
        }, key);
        return new Transaction(key.getKey().longValue(), transaction.kind(), transaction.category(), transaction.amount(), transaction.date());
    }
    public List<Transaction> find(YearMonth month) {
        return jdbc.query("SELECT id, kind, category, amount, occurred_on FROM transactions WHERE occurred_on >= ? AND occurred_on < ? ORDER BY occurred_on, id",
            (r, n) -> new Transaction(r.getLong("id"), r.getString("kind"), r.getString("category"), r.getBigDecimal("amount"), r.getDate("occurred_on").toLocalDate()),
            Date.valueOf(month.atDay(1)), Date.valueOf(month.plusMonths(1).atDay(1)));
    }
    public boolean delete(long id) { return jdbc.update("DELETE FROM transactions WHERE id = ?", id) == 1; }
}
