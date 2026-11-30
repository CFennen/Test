package com.benchmark.common.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditMetadata {
    private String createdBy;
    private Instant createdAt;
    private String correlationId;
    private String tenantId;
}
