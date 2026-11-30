package com.benchmark.app;

import static org.assertj.core.api.Assertions.assertThat;

import com.benchmark.common.BenchmarkConfig;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.service.BenchmarkOrchestrationService;
import com.benchmark.service.account.AccountService;
import com.benchmark.service.invoice.InvoiceService;
import com.benchmark.service.order.OrderService;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("bench-4")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:bench_profile_4;DB_CLOSE_DELAY=-1;MODE=PostgreSQL"
})
class ContextStartupProfileFourIT {

    @Autowired
    private BenchmarkOrchestrationService orchestrationService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private OrderService orderService;

    @Autowired
    private InvoiceService invoiceService;

    @Test
    void transactionalBulkPersistenceAndQueryWorkload() {
        int batchSize = 60 * BenchmarkConfig.scale();
        Map<String, Integer> seeded = orchestrationService.seedAllVerticals("P4", batchSize);
        assertThat(seeded.values().stream().mapToInt(Integer::intValue).sum())
                .isEqualTo(20 * batchSize);

        assertThat(accountService.findByStatus(RecordStatus.ACTIVE)).isNotEmpty();
        assertThat(orderService.findByStatus(RecordStatus.DRAFT)).isNotEmpty();
        assertThat(invoiceService.findByStatus(RecordStatus.ARCHIVED)).isNotEmpty();
        assertThat(orchestrationService.summarizeCounts().values().stream().mapToLong(Long::longValue).sum())
                .isEqualTo(20L * batchSize);
    }
}
