package com.benchmark.persistence.account;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<AccountEntity, Long> {

    Optional<AccountEntity> findByCode(String code);

    List<AccountEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<AccountEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
