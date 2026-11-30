package com.benchmark.persistence.contract;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContractRepository extends JpaRepository<ContractEntity, Long> {

    Optional<ContractEntity> findByCode(String code);

    List<ContractEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<ContractEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
