package com.portfolio.finance;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:finance;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.username=sa", "spring.datasource.password="
})
@AutoConfigureMockMvc
class ApiTest {
    @Autowired MockMvc mvc;
    @Test void monthlySummaryAndValidation() throws Exception {
        mvc.perform(post("/api/transactions").contentType("application/json")
            .content("{\"kind\":\"INCOME\",\"category\":\"salary\",\"amount\":1000.00,\"date\":\"2026-01-01\"}"))
            .andExpect(status().isCreated());
        mvc.perform(post("/api/transactions").contentType("application/json")
            .content("{\"kind\":\"EXPENSE\",\"category\":\"food\",\"amount\":100.50,\"date\":\"2026-01-02\"}"))
            .andExpect(status().isCreated());
        mvc.perform(get("/api/summary?month=2026-01"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.balance").value(899.5));
        mvc.perform(get("/api/summary?month=2026-02"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.balance").value(0));
        mvc.perform(get("/api/summary?month=wrong")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/transactions?month=2026-01&page=0&size=1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/transactions?month=2026-01&category=FOOD&page=0&size=1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$[0].category").value("food"));
        mvc.perform(get("/api/transactions?month=2026-01&category=food&page=1&size=1"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        mvc.perform(get("/api/transactions?month=2026-01&size=0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/transactions?month=2026-01&page=-1")).andExpect(status().isBadRequest());
        mvc.perform(delete("/api/transactions/9999")).andExpect(status().isNotFound());
    }
}
