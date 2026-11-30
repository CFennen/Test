package com.benchmark.persistence.milestone;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MilestoneRepository extends JpaRepository<MilestoneEntity, Long> {

    Optional<MilestoneEntity> findByCode(String code);

    List<MilestoneEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<MilestoneEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
