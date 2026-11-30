package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.auditlog.AuditLogCreateRequest;
import com.benchmark.domain.auditlog.AuditLogDetailDto;
import com.benchmark.domain.auditlog.AuditLogSummaryDto;
import com.benchmark.service.auditlog.AuditLogService;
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
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogController {

    private final AuditLogService auditLogService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AuditLogDetailDto create(@Valid @RequestBody AuditLogCreateRequest request) {
        return auditLogService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AuditLogDetailDto> getById(@PathVariable Long id) {
        return auditLogService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<AuditLogSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return auditLogService.findByStatus(status);
        }
        return auditLogService.findAll();
    }
}
