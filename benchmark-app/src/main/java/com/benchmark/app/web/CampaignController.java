package com.benchmark.app.web;

import com.benchmark.common.dto.RecordStatus;
import com.benchmark.domain.campaign.CampaignCreateRequest;
import com.benchmark.domain.campaign.CampaignDetailDto;
import com.benchmark.domain.campaign.CampaignSummaryDto;
import com.benchmark.service.campaign.CampaignService;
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
@RequestMapping("/api/v1/campaigns")
@RequiredArgsConstructor
public class CampaignController {

    private final CampaignService campaignService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampaignDetailDto create(@Valid @RequestBody CampaignCreateRequest request) {
        return campaignService.create(request);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CampaignDetailDto> getById(@PathVariable Long id) {
        return campaignService.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<CampaignSummaryDto> list(@RequestParam(required = false) RecordStatus status) {
        if (status != null) {
            return campaignService.findByStatus(status);
        }
        return campaignService.findAll();
    }
}
