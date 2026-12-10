package com.urbancart.api.report;

import com.urbancart.api.common.dto.TabularResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {
    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    @GetMapping
    public List<Map<String, Object>> listReports() {
        return service.listReports();
    }

    @GetMapping("/{reportId}")
    public TabularResult getReport(
            @PathVariable String reportId,
            @RequestParam MultiValueMap<String, String> parameters) {
        return service.run(reportId, new java.util.LinkedHashMap<>(parameters));
    }
}