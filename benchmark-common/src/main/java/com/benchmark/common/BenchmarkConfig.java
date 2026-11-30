package com.benchmark.common;

public final class BenchmarkConfig {

    public static final String SCALE_PROPERTY = "benchmark.scale";

    private BenchmarkConfig() {
    }

    public static int scale() {
        String raw = System.getProperty(SCALE_PROPERTY, System.getenv().getOrDefault("BENCHMARK_SCALE", "1"));
        try {
            int parsed = Integer.parseInt(raw.trim());
            return Math.max(1, parsed);
        } catch (NumberFormatException ex) {
            return 1;
        }
    }
}
