package com.benchmark.service.department;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.department.DepartmentCreateRequest;
import com.benchmark.domain.department.DepartmentDetailDto;
import com.benchmark.domain.department.DepartmentDomainMapper;
import com.benchmark.domain.department.DepartmentModel;
import com.benchmark.domain.department.DepartmentSummaryDto;
import com.benchmark.persistence.department.DepartmentEntity;
import com.benchmark.persistence.department.DepartmentEntityMapper;
import com.benchmark.persistence.department.DepartmentRepository;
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
public class DepartmentService {

    private final DepartmentRepository repository;
    private final DepartmentDomainMapper domainMapper;
    private final DepartmentEntityMapper entityMapper;

    @Transactional
    public DepartmentDetailDto create(@Valid DepartmentCreateRequest request) {
        DepartmentModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        DepartmentEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<DepartmentSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<DepartmentEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            DepartmentCreateRequest request = DepartmentCreateRequest.builder()
                    .code(prefix + "-DEPARTMENT-" + i)
                    .title("Department Item " + i)
                    .description("Deterministic benchmark record " + i + " for Department")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            DepartmentModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<DepartmentEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<DepartmentDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<DepartmentDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<DepartmentSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<DepartmentSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
