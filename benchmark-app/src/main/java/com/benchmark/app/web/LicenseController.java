package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.license.LicenseCreateRequest;
import com.benchmark.domain.license.LicenseDetailDto;
import com.benchmark.domain.license.LicenseSummaryDto;
import com.benchmark.service.license.LicenseService;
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
@RequestMapping("/api/v1/licenses")
@RequiredArgsConstructor
public class LicenseController {

    private final LicenseService licenseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LicenseDetailDto create(@Valid @RequestBody LicenseCreateRequest request) {
        return licenseService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LicenseDetailDto> getById(@PathVariable Long id) {
        return licenseService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<LicenseSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return licenseService.findByStatus(status);
        }
        return licenseService.findAll();
    }
}
