package com.benchmark.persistence.project;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<ProjectEntity, Long> {

    Optional<ProjectEntity> findByCode(String code);

    List<ProjectEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<ProjectEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
