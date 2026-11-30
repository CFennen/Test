package com.benchmark.common.compute;

import java.util.Arrays;

public final class MathWorkload {

    private MathWorkload() {
    }

    public static int countPrimesUpTo(int limit) {
        if (limit < 2) {
            return 0;
        }
        boolean[] composite = new boolean[limit + 1];
        int sqrt = (int) Math.sqrt(limit);
        for (int p = 2; p <= sqrt; p++) {
            if (!composite[p]) {
                for (int multiple = p * p; multiple <= limit; multiple += p) {
                    composite[multiple] = true;
                }
            }
        }
        int count = 0;
        for (int i = 2; i <= limit; i++) {
            if (!composite[i]) {
                count++;
            }
        }
        return count;
    }

    public static double multiplyDeterministicMatrices(int size, long seed) {
        double[] a = new double[size * size];
        double[] b = new double[size * size];
        double[] c = new double[size * size];

        long state = seed;
        for (int i = 0; i < size * size; i++) {
            state = state * 6364136223846793005L + 1442695040888963407L;
            a[i] = ((state >>> 33) & 0xFFFF) / 65536.0;
            state = state * 6364136223846793005L + 1442695040888963407L;
            b[i] = ((state >>> 33) & 0xFFFF) / 65536.0;
        }

        // Cache-friendly i-k-j order for deterministic floating-point throughput
        for (int i = 0; i < size; i++) {
            int rowOffset = i * size;
            for (int k = 0; k < size; k++) {
                double aik = a[rowOffset + k];
                int bRowOffset = k * size;
                for (int j = 0; j < size; j++) {
                    c[rowOffset + j] += aik * b[bRowOffset + j];
                }
            }
        }

        double checksum = 0.0;
        for (double v : c) {
            checksum += v;
        }
        return checksum;
    }

    public static long sortAndAggregate(int elementCount, long seed) {
        long[] values = new long[elementCount];
        long state = seed;
        for (int i = 0; i < elementCount; i++) {
            state = state * 6364136223846793005L + 1442695040888963407L;
            values[i] = state;
        }
        Arrays.sort(values);
        long checksum = 0;
        for (int i = 0; i < values.length; i += 17) {
            checksum ^= values[i];
        }
        return checksum;
    }
}
