package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.milestone.MilestoneCreateRequest;
import com.benchmark.domain.milestone.MilestoneDetailDto;
import com.benchmark.domain.milestone.MilestoneSummaryDto;
import com.benchmark.service.milestone.MilestoneService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/milestones")
@RequiredArgsConstructor
public class MilestoneController {

    private final MilestoneService milestoneService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MilestoneDetailDto create(@Valid @RequestBody MilestoneCreateRequest request) {
        return milestoneService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<MilestoneDetailDto> getById(@PathVariable Long id) {
        return milestoneService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<MilestoneSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return milestoneService.findByStatus(status);
        }
        return milestoneService.findAll();
    }
}
