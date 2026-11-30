package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.vendor.VendorCreateRequest;
import com.benchmark.domain.vendor.VendorDetailDto;
import com.benchmark.domain.vendor.VendorSummaryDto;
import com.benchmark.service.vendor.VendorService;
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
@RequestMapping("/api/v1/vendors")
@RequiredArgsConstructor
public class VendorController {

    private final VendorService vendorService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VendorDetailDto create(@Valid @RequestBody VendorCreateRequest request) {
        return vendorService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VendorDetailDto> getById(@PathVariable Long id) {
        return vendorService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<VendorSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return vendorService.findByStatus(status);
        }
        return vendorService.findAll();
    }
}
