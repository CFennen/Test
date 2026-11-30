package com.benchmark.service.vendor;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.vendor.VendorCreateRequest;
import com.benchmark.domain.vendor.VendorDetailDto;
import com.benchmark.domain.vendor.VendorDomainMapper;
import com.benchmark.domain.vendor.VendorModel;
import com.benchmark.domain.vendor.VendorSummaryDto;
import com.benchmark.persistence.vendor.VendorEntity;
import com.benchmark.persistence.vendor.VendorEntityMapper;
import com.benchmark.persistence.vendor.VendorRepository;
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
public class VendorService {

    private final VendorRepository repository;
    private final VendorDomainMapper domainMapper;
    private final VendorEntityMapper entityMapper;

    @Transactional
    public VendorDetailDto create(@Valid VendorCreateRequest request) {
        VendorModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        VendorEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<VendorSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<VendorEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            VendorCreateRequest request = VendorCreateRequest.builder()
                    .code(prefix + "-VENDOR-" + i)
                    .title("Vendor Item " + i)
                    .description("Deterministic benchmark record " + i + " for Vendor")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            VendorModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<VendorEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<VendorDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<VendorDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<VendorSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<VendorSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
