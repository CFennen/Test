package com.benchmark.service.contract;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.contract.ContractCreateRequest;
import com.benchmark.domain.contract.ContractDetailDto;
import com.benchmark.domain.contract.ContractDomainMapper;
import com.benchmark.domain.contract.ContractModel;
import com.benchmark.domain.contract.ContractSummaryDto;
import com.benchmark.persistence.contract.ContractEntity;
import com.benchmark.persistence.contract.ContractEntityMapper;
import com.benchmark.persistence.contract.ContractRepository;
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
public class ContractService {

    private final ContractRepository repository;
    private final ContractDomainMapper domainMapper;
    private final ContractEntityMapper entityMapper;

    @Transactional
    public ContractDetailDto create(@Valid ContractCreateRequest request) {
        ContractModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        ContractEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<ContractSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<ContractEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            ContractCreateRequest request = ContractCreateRequest.builder()
                    .code(prefix + "-CONTRACT-" + i)
                    .title("Contract Item " + i)
                    .description("Deterministic benchmark record " + i + " for Contract")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            ContractModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<ContractEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<ContractDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<ContractDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<ContractSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<ContractSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
