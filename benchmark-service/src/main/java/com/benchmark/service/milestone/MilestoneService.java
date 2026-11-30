package com.benchmark.service.milestone;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.milestone.MilestoneCreateRequest;
import com.benchmark.domain.milestone.MilestoneDetailDto;
import com.benchmark.domain.milestone.MilestoneDomainMapper;
import com.benchmark.domain.milestone.MilestoneModel;
import com.benchmark.domain.milestone.MilestoneSummaryDto;
import com.benchmark.persistence.milestone.MilestoneEntity;
import com.benchmark.persistence.milestone.MilestoneEntityMapper;
import com.benchmark.persistence.milestone.MilestoneRepository;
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
public class MilestoneService {

    private final MilestoneRepository repository;
    private final MilestoneDomainMapper domainMapper;
    private final MilestoneEntityMapper entityMapper;

    @Transactional
    public MilestoneDetailDto create(@Valid MilestoneCreateRequest request) {
        MilestoneModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        MilestoneEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<MilestoneSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<MilestoneEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            MilestoneCreateRequest request = MilestoneCreateRequest.builder()
                    .code(prefix + "-MILESTONE-" + i)
                    .title("Milestone Item " + i)
                    .description("Deterministic benchmark record " + i + " for Milestone")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            MilestoneModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<MilestoneEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<MilestoneDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<MilestoneDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<MilestoneSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<MilestoneSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
