import com.portfolio.finance.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
public class DomainTest {
    static Transaction tx(String kind, String category, String amount) {
        return new Transaction(null, kind, category, new BigDecimal(amount), LocalDate.of(2026,1,1));
    }
    public static void main(String[] args) {
        var summary = MonthlySummary.from(List.of(tx("INCOME","salary","5000"),tx("EXPENSE"," Food ","125.10"),tx("EXPENSE","food","24.90")));
        if (!summary.balance().equals(new BigDecimal("4850.00"))) throw new AssertionError("balance");
        if (!summary.expenseByCategory().get("food").equals(new BigDecimal("150.00"))) throw new AssertionError("category total");
        for (String invalid : List.of("-1","0","5.001","10000000000")) {
            try { tx("EXPENSE","food",invalid); throw new AssertionError("invalid amount accepted"); }
            catch (IllegalArgumentException expected) { }
        }
        if (!MonthlySummary.from(List.of()).balance().equals(new BigDecimal("0.00"))) throw new AssertionError("empty");
        System.out.println("Domain checks passed: balance, categories, invalid amounts, empty summary");
    }
}
