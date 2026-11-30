package com.benchmark.common.compute;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tools.jackson.databind.json.JsonMapper;

public final class JsonWorkload {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private JsonWorkload() {
    }

    public record LineItem(
            String sku,
            String description,
            int quantity,
            BigDecimal unitPrice,
            Map<String, String> attributes
    ) {
    }

    public record Envelope(
            String id,
            String tenant,
            Instant createdAt,
            List<String> tags,
            List<LineItem> items
    ) {
    }

    public static long roundTripBatch(int envelopes, int itemsPerEnvelope) {
        long totalBytes = 0;
        Instant baseTime = Instant.parse("2026-01-01T00:00:00Z");

        for (int i = 0; i < envelopes; i++) {
            List<LineItem> items = new ArrayList<>(itemsPerEnvelope);
            for (int j = 0; j < itemsPerEnvelope; j++) {
                Map<String, String> attrs = new LinkedHashMap<>();
                attrs.put("region", "eu-central-" + ((i + j) % 3));
                attrs.put("tier", (j % 2 == 0) ? "gold" : "standard");
                attrs.put("checksum", Integer.toHexString((i * 31) ^ (j * 17)));
                items.add(new LineItem(
                        "SKU-" + i + "-" + j,
                        "Deterministic benchmark item " + i + "/" + j,
                        (j % 9) + 1,
                        BigDecimal.valueOf((i % 100) * 100L + j * 15L, 2),
                        attrs
                ));
            }

            Envelope original = new Envelope(
                    "ENV-" + i,
                    "tenant-" + (i % 16),
                    baseTime.plusSeconds(i * 60L),
                    List.of("benchmark", "spring-boot-4", "java-25", "batch-" + (i % 8)),
                    items
            );

            String json = JSON_MAPPER.writeValueAsString(original);
            Envelope restored = JSON_MAPPER.readValue(json, Envelope.class);
            if (!original.id().equals(restored.id()) || restored.items().size() != itemsPerEnvelope) {
                throw new IllegalStateException("JSON round-trip mismatch for " + original.id());
            }
            totalBytes += json.length();
        }
        return totalBytes;
    }
}
