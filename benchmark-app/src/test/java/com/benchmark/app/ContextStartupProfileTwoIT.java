package com.benchmark.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.benchmark.common.BenchmarkConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("bench-2")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bench_profile_2;DB_CLOSE_DELAY=-1;MODE=PostgreSQL"
})
class ContextStartupProfileTwoIT {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void actuatorHealthValidationAndSeedViaHttp() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        // Validation error check (blank code, negative amount)
        mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "",
                                  "title": "X",
                                  "category": "retail",
                                  "status": "ACTIVE",
                                  "priority": 0,
                                  "amount": -5.00
                                }
                                """))
                .andExpect(status().isBadRequest());

        int items = 20 * BenchmarkConfig.scale();
        mockMvc.perform(post("/api/v1/benchmark/seed")
                        .param("prefix", "HTTP2")
                        .param("itemsPerVertical", String.valueOf(items)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.invoices").value(items));

        mockMvc.perform(get("/api/v1/benchmark/compute")
                        .param("seed", "profile-2")
                        .param("intensity", String.valueOf(Math.min(5, BenchmarkConfig.scale()))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.digest").isNotEmpty())
                .andExpect(jsonPath("$.primes").isNumber());
    }
}
