package com.benchmark.domain.subscription;

import com.benchmark.common.dto.RecordStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class SubscriptionModel {

    private Long id;

    @NotBlank
    @Size(min = 3, max = 64)
    private String code;

    @NotBlank
    @Size(min = 2, max = 160)
    private String title;

    @Size(max = 500)
    private String description;

    @NotBlank
    @Size(max = 64)
    private String category;

    @NotNull
    private RecordStatus status;

    @Min(1)
    @Max(100)
    private int priority;

    @NotNull
    @DecimalMin("0.00")
    private BigDecimal amount;

    @Size(max = 64)
    private String checksum;

    private Instant createdAt;
    private Instant updatedAt;
}
