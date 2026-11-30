package com.benchmark.persistence.campaign;

import com.benchmark.common.dto.RecordStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignRepository extends JpaRepository<CampaignEntity, Long> {

    Optional<CampaignEntity> findByCode(String code);

    List<CampaignEntity> findByStatusOrderByPriorityDesc(RecordStatus status);

    List<CampaignEntity> findByCategory(String category);

    long countByStatus(RecordStatus status);
}
