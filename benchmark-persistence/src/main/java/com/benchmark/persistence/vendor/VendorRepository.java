package com.benchmark.persistence.vendor;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VendorRepository extends JpaRepository<VendorEntity, Long> {

    Optional<VendorEntity> findByCode(String code);

    List<VendorEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<VendorEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
