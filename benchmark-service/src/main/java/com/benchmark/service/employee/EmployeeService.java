package com.benchmark.service.employee;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.employee.EmployeeCreateRequest;
import com.benchmark.domain.employee.EmployeeDetailDto;
import com.benchmark.domain.employee.EmployeeDomainMapper;
import com.benchmark.domain.employee.EmployeeModel;
import com.benchmark.domain.employee.EmployeeSummaryDto;
import com.benchmark.persistence.employee.EmployeeEntity;
import com.benchmark.persistence.employee.EmployeeEntityMapper;
import com.benchmark.persistence.employee.EmployeeRepository;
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
public class EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeDomainMapper domainMapper;
    private final EmployeeEntityMapper entityMapper;

    @Transactional
    public EmployeeDetailDto create(@Valid EmployeeCreateRequest request) {
        EmployeeModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        EmployeeEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<EmployeeSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<EmployeeEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            EmployeeCreateRequest request = EmployeeCreateRequest.builder()
                    .code(prefix + "-EMPLOYEE-" + i)
                    .title("Employee Item " + i)
                    .description("Deterministic benchmark record " + i + " for Employee")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            EmployeeModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<EmployeeEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<EmployeeDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<EmployeeDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<EmployeeSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<EmployeeSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
