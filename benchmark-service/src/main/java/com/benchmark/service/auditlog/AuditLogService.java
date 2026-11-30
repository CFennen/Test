package com.benchmark.service.auditlog;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.auditlog.AuditLogCreateRequest;
import com.benchmark.domain.auditlog.AuditLogDetailDto;
import com.benchmark.domain.auditlog.AuditLogDomainMapper;
import com.benchmark.domain.auditlog.AuditLogModel;
import com.benchmark.domain.auditlog.AuditLogSummaryDto;
import com.benchmark.persistence.auditlog.AuditLogEntity;
import com.benchmark.persistence.auditlog.AuditLogEntityMapper;
import com.benchmark.persistence.auditlog.AuditLogRepository;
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
public class AuditLogService {

    private final AuditLogRepository repository;
    private final AuditLogDomainMapper domainMapper;
    private final AuditLogEntityMapper entityMapper;

    @Transactional
    public AuditLogDetailDto create(@Valid AuditLogCreateRequest request) {
        AuditLogModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        AuditLogEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<AuditLogSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<AuditLogEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            AuditLogCreateRequest request = AuditLogCreateRequest.builder()
                    .code(prefix + "-AUDITLOG-" + i)
                    .title("AuditLog Item " + i)
                    .description("Deterministic benchmark record " + i + " for AuditLog")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            AuditLogModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<AuditLogEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<AuditLogDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<AuditLogDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<AuditLogSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<AuditLogSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
