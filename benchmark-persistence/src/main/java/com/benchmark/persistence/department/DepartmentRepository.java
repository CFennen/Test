package com.benchmark.persistence.department;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<DepartmentEntity, Long> {

    Optional<DepartmentEntity> findByCode(String code);

    List<DepartmentEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<DepartmentEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
