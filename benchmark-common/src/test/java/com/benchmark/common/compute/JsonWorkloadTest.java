package com.benchmark.common.compute;

import static org.assertj.core.api.Assertions.assertThat;

import com.benchmark.common.BenchmarkConfig;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class JsonWorkloadTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6})
    void jackson3RoundTripWorkload(int workerId) {
        int scale = BenchmarkConfig.scale();
        long bytes = JsonWorkload.roundTripBatch(600 * scale, 20 + (workerId % 4));
        assertThat(bytes).isGreaterThan(1_000_000L * scale);
    }
}
