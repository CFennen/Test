package com.benchmark.service.invoice;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.invoice.InvoiceCreateRequest;
import com.benchmark.domain.invoice.InvoiceDetailDto;
import com.benchmark.domain.invoice.InvoiceDomainMapper;
import com.benchmark.domain.invoice.InvoiceModel;
import com.benchmark.domain.invoice.InvoiceSummaryDto;
import com.benchmark.persistence.invoice.InvoiceEntity;
import com.benchmark.persistence.invoice.InvoiceEntityMapper;
import com.benchmark.persistence.invoice.InvoiceRepository;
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
public class InvoiceService {

    private final InvoiceRepository repository;
    private final InvoiceDomainMapper domainMapper;
    private final InvoiceEntityMapper entityMapper;

    @Transactional
    public InvoiceDetailDto create(@Valid InvoiceCreateRequest request) {
        InvoiceModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        InvoiceEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<InvoiceSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<InvoiceEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            InvoiceCreateRequest request = InvoiceCreateRequest.builder()
                    .code(prefix + "-INVOICE-" + i)
                    .title("Invoice Item " + i)
                    .description("Deterministic benchmark record " + i + " for Invoice")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            InvoiceModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<InvoiceEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<InvoiceDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<InvoiceDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<InvoiceSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<InvoiceSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
