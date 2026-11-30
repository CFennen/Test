package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.shipment.ShipmentCreateRequest;
import com.benchmark.domain.shipment.ShipmentDetailDto;
import com.benchmark.domain.shipment.ShipmentSummaryDto;
import com.benchmark.service.shipment.ShipmentService;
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
@RequestMapping("/api/v1/shipments")
@RequiredArgsConstructor
public class ShipmentController {

    private final ShipmentService shipmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ShipmentDetailDto create(@Valid @RequestBody ShipmentCreateRequest request) {
        return shipmentService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ShipmentDetailDto> getById(@PathVariable Long id) {
        return shipmentService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<ShipmentSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return shipmentService.findByStatus(status);
        }
        return shipmentService.findAll();
    }
}
