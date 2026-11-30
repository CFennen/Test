package com.benchmark.persistence.auditlog;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

    Optional<AuditLogEntity> findByCode(String code);

    List<AuditLogEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<AuditLogEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
