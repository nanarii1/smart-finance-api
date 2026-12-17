package com.portfolio.finance;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/api")
public class FinanceController {
    private final FinanceRepository repository;
    public FinanceController(FinanceRepository repository) { this.repository = repository; }
    @PostMapping("/transactions")
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction create(@RequestBody Transaction input) { return repository.add(input); }
    @GetMapping("/transactions")
    public List<Transaction> list(@RequestParam String month,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="50") int size,
            @RequestParam(required=false) String category) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("page must be >= 0 and size must be 1–100");
        if (category != null) {
            category = category.strip().toLowerCase(java.util.Locale.ROOT);
            if (category.isEmpty() || category.length() > 80) throw new IllegalArgumentException("Invalid category");
        }
        return repository.findPage(parseMonth(month), category, page, size);
    }
    @GetMapping("/summary")
    public MonthlySummary summary(@RequestParam String month) { return MonthlySummary.from(repository.find(parseMonth(month))); }
    @DeleteMapping("/transactions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        if (!repository.delete(id)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Transaction not found");
    }
    private YearMonth parseMonth(String month) {
        try { return YearMonth.parse(month); }
        catch (java.time.DateTimeException e) { throw new IllegalArgumentException("month must be YYYY-MM"); }
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String,String>> invalid(IllegalArgumentException error) {
        return ResponseEntity.badRequest().body(Map.of("error", error.getMessage()));
    }
}
