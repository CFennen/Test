package com.benchmark.persistence.invoice;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Long> {

    Optional<InvoiceEntity> findByCode(String code);

    List<InvoiceEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<InvoiceEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
