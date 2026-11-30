package com.benchmark.persistence.shipment;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShipmentRepository extends JpaRepository<ShipmentEntity, Long> {

    Optional<ShipmentEntity> findByCode(String code);

    List<ShipmentEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<ShipmentEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
