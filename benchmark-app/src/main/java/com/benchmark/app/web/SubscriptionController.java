package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.subscription.SubscriptionCreateRequest;
import com.benchmark.domain.subscription.SubscriptionDetailDto;
import com.benchmark.domain.subscription.SubscriptionSummaryDto;
import com.benchmark.service.subscription.SubscriptionService;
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
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionDetailDto create(@Valid @RequestBody SubscriptionCreateRequest request) {
        return subscriptionService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionDetailDto> getById(@PathVariable Long id) {
        return subscriptionService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<SubscriptionSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return subscriptionService.findByStatus(status);
        }
        return subscriptionService.findAll();
    }
}
