package com.benchmark.service.ticket;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.ticket.TicketCreateRequest;
import com.benchmark.domain.ticket.TicketDetailDto;
import com.benchmark.domain.ticket.TicketDomainMapper;
import com.benchmark.domain.ticket.TicketModel;
import com.benchmark.domain.ticket.TicketSummaryDto;
import com.benchmark.persistence.ticket.TicketEntity;
import com.benchmark.persistence.ticket.TicketEntityMapper;
import com.benchmark.persistence.ticket.TicketRepository;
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
public class TicketService {

    private final TicketRepository repository;
    private final TicketDomainMapper domainMapper;
    private final TicketEntityMapper entityMapper;

    @Transactional
    public TicketDetailDto create(@Valid TicketCreateRequest request) {
        TicketModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        TicketEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<TicketSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<TicketEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            TicketCreateRequest request = TicketCreateRequest.builder()
                    .code(prefix + "-TICKET-" + i)
                    .title("Ticket Item " + i)
                    .description("Deterministic benchmark record " + i + " for Ticket")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            TicketModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<TicketEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<TicketDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<TicketDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<TicketSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<TicketSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
