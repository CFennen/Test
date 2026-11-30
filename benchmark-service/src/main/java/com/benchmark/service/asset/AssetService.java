package com.benchmark.service.asset;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.asset.AssetCreateRequest;
import com.benchmark.domain.asset.AssetDetailDto;
import com.benchmark.domain.asset.AssetDomainMapper;
import com.benchmark.domain.asset.AssetModel;
import com.benchmark.domain.asset.AssetSummaryDto;
import com.benchmark.persistence.asset.AssetEntity;
import com.benchmark.persistence.asset.AssetEntityMapper;
import com.benchmark.persistence.asset.AssetRepository;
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
public class AssetService {

    private final AssetRepository repository;
    private final AssetDomainMapper domainMapper;
    private final AssetEntityMapper entityMapper;

    @Transactional
    public AssetDetailDto create(@Valid AssetCreateRequest request) {
        AssetModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        AssetEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<AssetSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<AssetEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            AssetCreateRequest request = AssetCreateRequest.builder()
                    .code(prefix + "-ASSET-" + i)
                    .title("Asset Item " + i)
                    .description("Deterministic benchmark record " + i + " for Asset")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            AssetModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<AssetEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<AssetDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<AssetDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<AssetSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<AssetSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
