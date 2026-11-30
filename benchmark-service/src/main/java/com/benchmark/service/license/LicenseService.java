package com.benchmark.service.license;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.license.LicenseCreateRequest;
import com.benchmark.domain.license.LicenseDetailDto;
import com.benchmark.domain.license.LicenseDomainMapper;
import com.benchmark.domain.license.LicenseModel;
import com.benchmark.domain.license.LicenseSummaryDto;
import com.benchmark.persistence.license.LicenseEntity;
import com.benchmark.persistence.license.LicenseEntityMapper;
import com.benchmark.persistence.license.LicenseRepository;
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
public class LicenseService {

    private final LicenseRepository repository;
    private final LicenseDomainMapper domainMapper;
    private final LicenseEntityMapper entityMapper;

    @Transactional
    public LicenseDetailDto create(@Valid LicenseCreateRequest request) {
        LicenseModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        LicenseEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<LicenseSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<LicenseEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            LicenseCreateRequest request = LicenseCreateRequest.builder()
                    .code(prefix + "-LICENSE-" + i)
                    .title("License Item " + i)
                    .description("Deterministic benchmark record " + i + " for License")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            LicenseModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<LicenseEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<LicenseDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<LicenseDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<LicenseSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<LicenseSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
