package com.benchmark.persistence.subscription;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<SubscriptionEntity, Long> {

    Optional<SubscriptionEntity> findByCode(String code);

    List<SubscriptionEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<SubscriptionEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
