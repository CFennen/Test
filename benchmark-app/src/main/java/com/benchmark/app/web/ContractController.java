package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.contract.ContractCreateRequest;
import com.benchmark.domain.contract.ContractDetailDto;
import com.benchmark.domain.contract.ContractSummaryDto;
import com.benchmark.service.contract.ContractService;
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
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContractDetailDto create(@Valid @RequestBody ContractCreateRequest request) {
        return contractService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContractDetailDto> getById(@PathVariable Long id) {
        return contractService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<ContractSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return contractService.findByStatus(status);
        }
        return contractService.findAll();
    }
}
