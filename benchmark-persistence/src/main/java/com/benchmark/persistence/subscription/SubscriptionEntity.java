package com.benchmark.persistence.subscription;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.persistence.BaseAuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(
        name = "tbl_subscriptions",
        indexes = {
                @Index(name = "idx_tbl_subscriptions_code", columnList = "code", unique = true),
                @Index(name = "idx_tbl_subscriptions_status_priority", columnList = "status,priority"),
                @Index(name = "idx_tbl_subscriptions_category", columnList = "category")
        }
)
public class SubscriptionEntity extends BaseAuditableEntity {

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 64)
    private String category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 24)
    private RecordStatus status;

    @Column(nullable = false)
    private int priority;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(length = 64)
    private String checksum;
}
