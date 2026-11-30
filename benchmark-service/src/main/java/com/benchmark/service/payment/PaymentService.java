package com.benchmark.service.payment;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.payment.PaymentCreateRequest;
import com.benchmark.domain.payment.PaymentDetailDto;
import com.benchmark.domain.payment.PaymentDomainMapper;
import com.benchmark.domain.payment.PaymentModel;
import com.benchmark.domain.payment.PaymentSummaryDto;
import com.benchmark.persistence.payment.PaymentEntity;
import com.benchmark.persistence.payment.PaymentEntityMapper;
import com.benchmark.persistence.payment.PaymentRepository;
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
public class PaymentService {

    private final PaymentRepository repository;
    private final PaymentDomainMapper domainMapper;
    private final PaymentEntityMapper entityMapper;

    @Transactional
    public PaymentDetailDto create(@Valid PaymentCreateRequest request) {
        PaymentModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        PaymentEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<PaymentSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<PaymentEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            PaymentCreateRequest request = PaymentCreateRequest.builder()
                    .code(prefix + "-PAYMENT-" + i)
                    .title("Payment Item " + i)
                    .description("Deterministic benchmark record " + i + " for Payment")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            PaymentModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<PaymentEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<PaymentDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<PaymentDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<PaymentSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<PaymentSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
