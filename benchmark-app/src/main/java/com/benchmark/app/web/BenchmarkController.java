package com.benchmark.app.web;

import com.benchmark.service.BenchmarkOrchestrationService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/benchmark")
@RequiredArgsConstructor
public class BenchmarkController {

    private final BenchmarkOrchestrationService orchestrationService;

    @GetMapping("/summary")
    public Map<String, Long> summary() {
        return orchestrationService.summarizeCounts();
    }

    @PostMapping("/seed")
    public Map<String, Integer> seed(
            @RequestParam(defaultValue = "API") String prefix,
            @RequestParam(defaultValue = "10") int itemsPerVertical
    ) {
        return orchestrationService.seedAllVerticals(prefix, itemsPerVertical);
    }

    @GetMapping("/compute")
    public Map<String, Object> compute(
            @RequestParam(defaultValue = "ci-benchmark") String seed,
            @RequestParam(defaultValue = "1") int intensity
    ) {
        return orchestrationService.executeDeterministicCompute(seed, intensity);
    }
}
