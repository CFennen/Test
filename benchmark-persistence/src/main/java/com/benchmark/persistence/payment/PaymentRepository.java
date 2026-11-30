package com.benchmark.persistence.payment;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {

    Optional<PaymentEntity> findByCode(String code);

    List<PaymentEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<PaymentEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
