package com.benchmark.persistence.ticket;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<TicketEntity, Long> {

    Optional<TicketEntity> findByCode(String code);

    List<TicketEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<TicketEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
