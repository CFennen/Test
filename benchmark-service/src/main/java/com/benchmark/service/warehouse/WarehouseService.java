package com.benchmark.service.warehouse;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.warehouse.WarehouseCreateRequest;
import com.benchmark.domain.warehouse.WarehouseDetailDto;
import com.benchmark.domain.warehouse.WarehouseDomainMapper;
import com.benchmark.domain.warehouse.WarehouseModel;
import com.benchmark.domain.warehouse.WarehouseSummaryDto;
import com.benchmark.persistence.warehouse.WarehouseEntity;
import com.benchmark.persistence.warehouse.WarehouseEntityMapper;
import com.benchmark.persistence.warehouse.WarehouseRepository;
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
public class WarehouseService {

    private final WarehouseRepository repository;
    private final WarehouseDomainMapper domainMapper;
    private final WarehouseEntityMapper entityMapper;

    @Transactional
    public WarehouseDetailDto create(@Valid WarehouseCreateRequest request) {
        WarehouseModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        WarehouseEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<WarehouseSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<WarehouseEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            WarehouseCreateRequest request = WarehouseCreateRequest.builder()
                    .code(prefix + "-WAREHOUSE-" + i)
                    .title("Warehouse Item " + i)
                    .description("Deterministic benchmark record " + i + " for Warehouse")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            WarehouseModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<WarehouseEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<WarehouseDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<WarehouseDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<WarehouseSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<WarehouseSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
