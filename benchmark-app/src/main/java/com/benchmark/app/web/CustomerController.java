package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.customer.CustomerCreateRequest;
import com.benchmark.domain.customer.CustomerDetailDto;
import com.benchmark.domain.customer.CustomerSummaryDto;
import com.benchmark.service.customer.CustomerService;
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
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerDetailDto create(@Valid @RequestBody CustomerCreateRequest request) {
        return customerService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerDetailDto> getById(@PathVariable Long id) {
        return customerService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<CustomerSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return customerService.findByStatus(status);
        }
        return customerService.findAll();
    }
}
