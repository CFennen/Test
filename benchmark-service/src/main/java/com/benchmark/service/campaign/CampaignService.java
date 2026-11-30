package com.benchmark.service.campaign;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.campaign.CampaignCreateRequest;
import com.benchmark.domain.campaign.CampaignDetailDto;
import com.benchmark.domain.campaign.CampaignDomainMapper;
import com.benchmark.domain.campaign.CampaignModel;
import com.benchmark.domain.campaign.CampaignSummaryDto;
import com.benchmark.persistence.campaign.CampaignEntity;
import com.benchmark.persistence.campaign.CampaignEntityMapper;
import com.benchmark.persistence.campaign.CampaignRepository;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@RequiredArgsConstructor
public class CampaignService {

    private final CampaignRepository repository;
    private final CampaignDomainMapper domainMapper;
    private final CampaignEntityMapper entityMapper;

    @Transactional
    public CampaignDetailDto create(@Valid CampaignCreateRequest request) {
        CampaignModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        CampaignEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<CampaignSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<CampaignEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            CampaignCreateRequest request = CampaignCreateRequest.builder()
                    .code(prefix + "-CAMPAIGN-" + i)
                    .title("Campaign Item " + i)
                    .description("Deterministic benchmark record " + i + " for Campaign")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            CampaignModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<CampaignEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<CampaignDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<CampaignDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<CampaignSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<CampaignSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
