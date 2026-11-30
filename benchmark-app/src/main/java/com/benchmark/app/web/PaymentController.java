package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.payment.PaymentCreateRequest;
import com.benchmark.domain.payment.PaymentDetailDto;
import com.benchmark.domain.payment.PaymentSummaryDto;
import com.benchmark.service.payment.PaymentService;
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
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentDetailDto create(@Valid @RequestBody PaymentCreateRequest request) {
        return paymentService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentDetailDto> getById(@PathVariable Long id) {
        return paymentService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<PaymentSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return paymentService.findByStatus(status);
        }
        return paymentService.findAll();
    }
}
