package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.department.DepartmentCreateRequest;
import com.benchmark.domain.department.DepartmentDetailDto;
import com.benchmark.domain.department.DepartmentSummaryDto;
import com.benchmark.service.department.DepartmentService;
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
@RequestMapping("/api/v1/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentDetailDto create(@Valid @RequestBody DepartmentCreateRequest request) {
        return departmentService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDetailDto> getById(@PathVariable Long id) {
        return departmentService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<DepartmentSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return departmentService.findByStatus(status);
        }
        return departmentService.findAll();
    }
}
