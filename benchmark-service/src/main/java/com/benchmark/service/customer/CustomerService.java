package com.benchmark.service.customer;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.customer.CustomerCreateRequest;
import com.benchmark.domain.customer.CustomerDetailDto;
import com.benchmark.domain.customer.CustomerDomainMapper;
import com.benchmark.domain.customer.CustomerModel;
import com.benchmark.domain.customer.CustomerSummaryDto;
import com.benchmark.persistence.customer.CustomerEntity;
import com.benchmark.persistence.customer.CustomerEntityMapper;
import com.benchmark.persistence.customer.CustomerRepository;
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
public class CustomerService {

    private final CustomerRepository repository;
    private final CustomerDomainMapper domainMapper;
    private final CustomerEntityMapper entityMapper;

    @Transactional
    public CustomerDetailDto create(@Valid CustomerCreateRequest request) {
        CustomerModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        CustomerEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<CustomerSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<CustomerEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            CustomerCreateRequest request = CustomerCreateRequest.builder()
                    .code(prefix + "-CUSTOMER-" + i)
                    .title("Customer Item " + i)
                    .description("Deterministic benchmark record " + i + " for Customer")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            CustomerModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<CustomerEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<CustomerDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<CustomerDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<CustomerSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<CustomerSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
