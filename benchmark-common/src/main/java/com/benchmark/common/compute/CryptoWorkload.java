package com.benchmark.common.compute;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class CryptoWorkload {

    private static final HexFormat HEX = HexFormat.of();

    private CryptoWorkload() {
    }

    public static String pbkdf2Chain(String seed, int rounds, int iterationsPerRound) {
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] salt = ("ci-benchmark-salt:" + seed).getBytes(StandardCharsets.UTF_8);
            String current = seed;
            for (int r = 0; r < rounds; r++) {
                PBEKeySpec spec = new PBEKeySpec(current.toCharArray(), salt, iterationsPerRound, 256);
                byte[] derived = factory.generateSecret(spec).getEncoded();
                spec.clearPassword();
                current = HEX.formatHex(derived);
                salt = derived;
            }
            return current;
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("PBKDF2 computation failed", ex);
        }
    }

    public static String sha256Chain(String seed, int iterations) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] state = seed.getBytes(StandardCharsets.UTF_8);
            for (int i = 0; i < iterations; i++) {
                digest.update(state);
                digest.update((byte) (i & 0xFF));
                state = digest.digest();
            }
            return HEX.formatHex(state);
        } catch (GeneralSecurityException ex) {
            throw new IllegalStateException("SHA-256 computation failed", ex);
        }
    }
}
