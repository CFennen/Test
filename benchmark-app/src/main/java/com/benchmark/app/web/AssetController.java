package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.asset.AssetCreateRequest;
import com.benchmark.domain.asset.AssetDetailDto;
import com.benchmark.domain.asset.AssetSummaryDto;
import com.benchmark.service.asset.AssetService;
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
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService assetService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssetDetailDto create(@Valid @RequestBody AssetCreateRequest request) {
        return assetService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetDetailDto> getById(@PathVariable Long id) {
        return assetService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<AssetSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return assetService.findByStatus(status);
        }
        return assetService.findAll();
    }
}
