package com.benchmark.service.project;

import com.benchmark.common.compute.CryptoWorkload;
import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.project.ProjectCreateRequest;
import com.benchmark.domain.project.ProjectDetailDto;
import com.benchmark.domain.project.ProjectDomainMapper;
import com.benchmark.domain.project.ProjectModel;
import com.benchmark.domain.project.ProjectSummaryDto;
import com.benchmark.persistence.project.ProjectEntity;
import com.benchmark.persistence.project.ProjectEntityMapper;
import com.benchmark.persistence.project.ProjectRepository;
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
public class ProjectService {

    private final ProjectRepository repository;
    private final ProjectDomainMapper domainMapper;
    private final ProjectEntityMapper entityMapper;

    @Transactional
    public ProjectDetailDto create(@Valid ProjectCreateRequest request) {
        ProjectModel model = domainMapper.toModel(request);
        model.setChecksum(CryptoWorkload.sha256Chain(request.getCode() + ":" + request.getTitle(), 256));
        ProjectEntity saved = repository.save(entityMapper.toEntity(model));
        return domainMapper.toDetail(entityMapper.toModel(saved));
    }

    @Transactional
    public List<ProjectSummaryDto> createDeterministicBatch(String prefix, int count) {
        List<ProjectEntity> entities = new ArrayList<>(count);
        RecordStatus[] statuses = RecordStatus.values();
        for (int i = 0; i < count; i++) {
            ProjectCreateRequest request = ProjectCreateRequest.builder()
                    .code(prefix + "-PROJECT-" + i)
                    .title("Project Item " + i)
                    .description("Deterministic benchmark record " + i + " for Project")
                    .category("cat-" + (i % 5))
                    .status(statuses[i % statuses.length])
                    .priority((i % 100) + 1)
                    .amount(BigDecimal.valueOf((i + 1L) * 125L, 2))
                    .build();
            ProjectModel model = domainMapper.toModel(request);
            model.setChecksum(CryptoWorkload.sha256Chain(request.getCode(), 64));
            entities.add(entityMapper.toEntity(model));
        }
        List<ProjectEntity> saved = repository.saveAll(entities);
        return domainMapper.toSummaryList(entityMapper.toModels(saved));
    }

    @Transactional(readOnly = true)
    public Optional<ProjectDetailDto> findById(Long id) {
        return repository.findById(id)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public Optional<ProjectDetailDto> findByCode(String code) {
        return repository.findByCode(code)
                .map(entityMapper::toModel)
                .map(domainMapper::toDetail);
    }

    @Transactional(readOnly = true)
    public List<ProjectSummaryDto> findAll() {
        return domainMapper.toSummaryList(entityMapper.toModels(repository.findAll()));
    }

    @Transactional(readOnly = true)
    public List<ProjectSummaryDto> findByStatus(RecordStatus status) {
        return domainMapper.toSummaryList(
                entityMapper.toModels(repository.findByStatusOrderByPriorityDesc(status))
        );
    }

    @Transactional(readOnly = true)
    public long count() {
        return repository.count();
    }
}
