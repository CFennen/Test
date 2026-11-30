package com.benchmark.common.compute;

import static org.assertj.core.api.Assertions.assertThat;

import com.benchmark.common.BenchmarkConfig;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MathWorkloadTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4})
    void primeSieveWorkload(int workerId) {
        int scale = BenchmarkConfig.scale();
        int totalPrimes = 0;
        for (int i = 0; i < 4 * scale; i++) {
            totalPrimes += MathWorkload.countPrimesUpTo(4_000_000 + workerId * 1_000);
        }
        assertThat(totalPrimes).isGreaterThan(280_000 * 4 * scale);
    }

    @ParameterizedTest
    @ValueSource(longs = {11L, 23L, 37L, 53L, 71L, 89L})
    void matrixMultiplicationWorkload(long seed) {
        int scale = BenchmarkConfig.scale();
        double checksum = 0.0;
        for (int i = 0; i < scale; i++) {
            checksum += MathWorkload.multiplyDeterministicMatrices(384, seed + i);
        }
        assertThat(checksum).isGreaterThan(0.0);
    }

    @ParameterizedTest
    @ValueSource(longs = {101L, 202L, 303L, 404L})
    void sortingAndAggregationWorkload(long seed) {
        int scale = BenchmarkConfig.scale();
        long combined = 0L;
        for (int i = 0; i < 2 * scale; i++) {
            combined ^= MathWorkload.sortAndAggregate(1_200_000, seed + i);
        }
        assertThat(combined).isNotZero();
    }
}
