package com.benchmark.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.benchmark.common.BenchmarkConfig;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.account.AccountCreateRequest;
import com.benchmark.domain.account.AccountDetailDto;
import com.benchmark.domain.account.AccountDomainMapper;
import com.benchmark.persistence.account.AccountEntity;
import com.benchmark.persistence.account.AccountEntityMapper;
import com.benchmark.persistence.account.AccountRepository;
import com.benchmark.service.account.AccountService;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;

class ServiceWorkloadTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4})
    void serviceCreateAndEnrichThroughput(int worker) {
        AccountRepository repository = mock(AccountRepository.class);
        when(repository.save(any(AccountEntity.class))).thenAnswer(inv -> {
            AccountEntity entity = inv.getArgument(0);
            entity.setId(1L);
            return entity;
        });

        AccountService service = new AccountService(
                repository,
                Mappers.getMapper(AccountDomainMapper.class),
                Mappers.getMapper(AccountEntityMapper.class)
        );

        int iterations = 1_500 * BenchmarkConfig.scale();
        for (int i = 0; i < iterations; i++) {
            AccountCreateRequest req = AccountCreateRequest.builder()
                    .code("SVC-" + worker + "-" + i)
                    .title("Service Benchmark " + i)
                    .description("Deterministic service unit test")
                    .category("svc-" + (i % 5))
                    .status(RecordStatus.ACTIVE)
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 50L, 2))
                    .build();
            AccountDetailDto dto = service.create(req);
            assertThat(dto.getChecksum()).hasSize(64);
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4})
    void orchestrationComputeUnitWorkload(int worker) {
        BenchmarkOrchestrationService orchestration = new BenchmarkOrchestrationService(
                null, null, null, null, null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null, null
        );
        Map<String, Object> result = orchestration.executeDeterministicCompute(
                "unit-worker-" + worker,
                Math.min(10, 2 * BenchmarkConfig.scale())
        );
        assertThat(result).containsKeys("digest", "primes", "jsonBytes");
        assertThat((String) result.get("digest")).hasSize(64);
        assertThat((Integer) result.get("primes")).isGreaterThan(20_000);
    }
}
