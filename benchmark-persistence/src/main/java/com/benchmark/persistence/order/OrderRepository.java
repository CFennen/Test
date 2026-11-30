package com.benchmark.persistence.order;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    Optional<OrderEntity> findByCode(String code);

    List<OrderEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<OrderEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
