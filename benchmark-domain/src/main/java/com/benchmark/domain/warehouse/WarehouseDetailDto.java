package com.benchmark.domain.warehouse;

import com.benchmark.common.dto.RecordStatus;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseDetailDto {
    private Long id;
    private String code;
    private String title;
    private String description;
    private String category;
    private RecordStatus status;
    private int priority;
    private BigDecimal amount;
    private String checksum;
    private Instant createdAt;
    private Instant updatedAt;
}
