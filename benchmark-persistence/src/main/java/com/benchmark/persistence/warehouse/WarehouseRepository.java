package com.benchmark.persistence.warehouse;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseRepository extends JpaRepository<WarehouseEntity, Long> {

    Optional<WarehouseEntity> findByCode(String code);

    List<WarehouseEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<WarehouseEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
