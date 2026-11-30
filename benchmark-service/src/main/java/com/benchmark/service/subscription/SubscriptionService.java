package com.benchmark.service.subscription;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.subscription.SubscriptionCreateRequest;
import com.benchmark.domain.subscription.SubscriptionDetailDto;
import com.benchmark.domain.subscription.SubscriptionDomainMapper;
import com.benchmark.domain.subscription.SubscriptionModel;
import com.benchmark.domain.subscription.SubscriptionSummaryDto;
import com.benchmark.persistence.subscription.SubscriptionEntity;
import com.benchmark.persistence.subscription.SubscriptionEntityMapper;
import com.benchmark.persistence.subscription.SubscriptionRepository;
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
public class SubscriptionService {

    private final SubscriptionRepository repository;
    private final SubscriptionDomainMapper domainMapper;
    private final SubscriptionEntityMapper entityMapper;

    @Transactional
    public SubscriptionDetailDto create(@Valid SubscriptionCreateRequest request) {
        SubscriptionModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        SubscriptionEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<SubscriptionSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<SubscriptionEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            SubscriptionCreateRequest request = SubscriptionCreateRequest.builder()
                    .code(prefix + "-SUBSCRIPTION-" + i)
                    .title("Subscription Item " + i)
                    .description("Deterministic benchmark record " + i + " for Subscription")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            SubscriptionModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<SubscriptionEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<SubscriptionDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<SubscriptionDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<SubscriptionSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
