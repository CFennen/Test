package com.benchmark.persistence.employee;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long> {

    Optional<EmployeeEntity> findByCode(String code);

    List<EmployeeEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<EmployeeEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
