package com.benchmark.service.shipment;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.shipment.ShipmentCreateRequest;
import com.benchmark.domain.shipment.ShipmentDetailDto;
import com.benchmark.domain.shipment.ShipmentDomainMapper;
import com.benchmark.domain.shipment.ShipmentModel;
import com.benchmark.domain.shipment.ShipmentSummaryDto;
import com.benchmark.persistence.shipment.ShipmentEntity;
import com.benchmark.persistence.shipment.ShipmentEntityMapper;
import com.benchmark.persistence.shipment.ShipmentRepository;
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
public class ShipmentService {

    private final ShipmentRepository repository;
    private final ShipmentDomainMapper domainMapper;
    private final ShipmentEntityMapper entityMapper;

    @Transactional
    public ShipmentDetailDto create(@Valid ShipmentCreateRequest request) {
        ShipmentModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        ShipmentEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<ShipmentSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<ShipmentEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            ShipmentCreateRequest request = ShipmentCreateRequest.builder()
                    .code(prefix + "-SHIPMENT-" + i)
                    .title("Shipment Item " + i)
                    .description("Deterministic benchmark record " + i + " for Shipment")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            ShipmentModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<ShipmentEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<ShipmentDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<ShipmentDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<ShipmentSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<ShipmentSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
