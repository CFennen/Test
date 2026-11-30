package com.benchmark.persistence.asset;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends JpaRepository<AssetEntity, Long> {

    Optional<AssetEntity> findByCode(String code);

    List<AssetEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<AssetEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
