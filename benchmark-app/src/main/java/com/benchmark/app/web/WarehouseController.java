package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.warehouse.WarehouseCreateRequest;
import com.benchmark.domain.warehouse.WarehouseDetailDto;
import com.benchmark.domain.warehouse.WarehouseSummaryDto;
import com.benchmark.service.warehouse.WarehouseService;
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
@RequestMapping("/api/v1/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WarehouseDetailDto create(@Valid @RequestBody WarehouseCreateRequest request) {
        return warehouseService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<WarehouseDetailDto> getById(@PathVariable Long id) {
        return warehouseService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<WarehouseSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return warehouseService.findByStatus(status);
        }
        return warehouseService.findAll();
    }
}
