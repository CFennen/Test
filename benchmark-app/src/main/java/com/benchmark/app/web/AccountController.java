package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.account.AccountCreateRequest;
import com.benchmark.domain.account.AccountDetailDto;
import com.benchmark.domain.account.AccountSummaryDto;
import com.benchmark.service.account.AccountService;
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
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AccountDetailDto create(@Valid @RequestBody AccountCreateRequest request) {
        return accountService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountDetailDto> getById(@PathVariable Long id) {
        return accountService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<AccountSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return accountService.findByStatus(status);
        }
        return accountService.findAll();
    }
}
