package com.benchmark.domain.contract;

import com.benchmark.common.dto.RecordStatus;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContractSummaryDto {
    private Long id;
    private String code;
    private String title;
    private String category;
    private RecordStatus status;
    private int priority;
    private BigDecimal amount;
}
