package com.benchmark.persistence.license;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LicenseRepository extends JpaRepository<LicenseEntity, Long> {

    Optional<LicenseEntity> findByCode(String code);

    List<LicenseEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<LicenseEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
