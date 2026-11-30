package com.benchmark.common.compute;

import static org.assertj.core.api.Assertions.assertThat;

import com.benchmark.common.BenchmarkConfig;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CryptoWorkloadTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8})
    void pbkdf2KeyDerivationWorkload(int workerId) {
        int scale = BenchmarkConfig.scale();
        String hash = CryptoWorkload.pbkdf2Chain("worker-" + workerId, 6 * scale, 12_000);
        assertThat(hash).hasSize(64);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8})
    void sha256ChainWorkload(int workerId) {
        int scale = BenchmarkConfig.scale();
        String hash = CryptoWorkload.sha256Chain("chain-" + workerId, 350_000 * scale);
        assertThat(hash).hasSize(64);
    }
}
