package com.benchmark.persistence.customer;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    Optional<CustomerEntity> findByCode(String code);

    List<CustomerEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<CustomerEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
