package com.benchmark.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.benchmark.common.BenchmarkConfig;
import com.benchmark.service.BenchmarkOrchestrationService;
import java.util.Map;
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
@ActiveProfiles("bench-1")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bench_profile_1;DB_CLOSE_DELAY=-1;MODE=PostgreSQL"
})
class ContextStartupProfileOneIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BenchmarkOrchestrationService orchestrationService;

    @Test
    void seedAllTwentyVerticalsAndVerifySummaryEndpoint() throws Exception {
        int itemsPerVertical = 30 * BenchmarkConfig.scale();
        Map<String, Integer> seeded = orchestrationService.seedAllVerticals("P1", itemsPerVertical);
        assertThat(seeded).hasSize(20);
        assertThat(seeded.values()).allMatch(count -> count == itemsPerVertical);

        mockMvc.perform(get("/api/v1/benchmark/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accounts").value(itemsPerVertical))
                .andExpect(jsonPath("$.orders").value(itemsPerVertical))
                .andExpect(jsonPath("$.auditLogs").value(itemsPerVertical));

        mockMvc.perform(post("/api/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "P1-REST-ACCOUNT-1",
                                  "title": "Integration Test Account",
                                  "description": "Created via MockMvc in Spring Boot 4",
                                  "category": "enterprise",
                                  "status": "ACTIVE",
                                  "priority": 10,
                                  "amount": 1234.56
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("P1-REST-ACCOUNT-1"))
                .andExpect(jsonPath("$.checksum").isNotEmpty());
    }
}
