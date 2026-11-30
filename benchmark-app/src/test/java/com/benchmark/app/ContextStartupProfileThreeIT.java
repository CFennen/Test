package com.benchmark.app;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.benchmark.common.BenchmarkConfig;
import java.util.List;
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
@ActiveProfiles("bench-3")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bench_profile_3;DB_CLOSE_DELAY=-1;MODE=PostgreSQL"
})
class ContextStartupProfileThreeIT {

    private static final List<String> SLUGS = List.of(
            "accounts", "orders", "invoices", "products", "customers",
            "shipments", "warehouses", "payments", "contracts", "tickets",
            "employees", "departments", "projects", "milestones", "assets",
            "vendors", "campaigns", "subscriptions", "licenses", "audit-logs"
    );

    @Autowired
    private MockMvc mockMvc;

    @Test
    void exerciseAllTwentyRestControllersEndToEnd() throws Exception {
        int rounds = 5 * BenchmarkConfig.scale();
        for (String slug : SLUGS) {
            for (int r = 0; r < rounds; r++) {
                String payload = """
                        {
                          "code": "E2E-%s-%d",
                          "title": "End-to-end %s %d",
                          "description": "Full HTTP + Jackson 3 + Service + JPA + H2 roundtrip",
                          "category": "e2e",
                          "status": "ACTIVE",
                          "priority": %d,
                          "amount": 99.95
                        }
                        """.formatted(slug.toUpperCase(), r, slug, r, (r % 99) + 1);

                mockMvc.perform(post("/api/v1/" + slug)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(payload))
                        .andExpect(status().isCreated())
                        .andExpect(jsonPath("$.code").value("E2E-" + slug.toUpperCase() + "-" + r));
            }

            mockMvc.perform(get("/api/v1/" + slug).param("status", "ACTIVE"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(rounds));
        }
    }
}
