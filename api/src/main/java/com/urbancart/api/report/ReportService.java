package com.urbancart.api.report;

import com.urbancart.api.common.dto.QueryResult;
import com.urbancart.api.common.dto.ResultMeta;
import com.urbancart.api.common.dto.TabularResult;
import com.urbancart.api.param.ParamParser;
import com.urbancart.api.param.ParamValues;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {
    private final ReportRegistry registry;
    private final ReportQueryRepository repository;
    private final ParamParser paramParser;

    public ReportService(ReportRegistry registry, ReportQueryRepository repository, ParamParser paramParser) {
        this.registry = registry;
        this.repository = repository;
        this.paramParser = paramParser;
    }

    public List<Map<String, Object>> listReports() {
        return registry.all().stream()
                .sorted(Comparator.comparing(Report::id))
                .map(Report::metadata)
                .toList();
    }

    public TabularResult run(String reportId) {
        return run(reportId, Map.of());
    }

    @Cacheable(value = "reports", key = "#reportId + ':' + #supplied")
    public TabularResult run(String reportId, Map<String, List<String>> supplied) {
        Report report = registry.get(reportId);
        ParamValues parsed = paramParser.parse(report.params(), supplied);
        QueryResult result = repository.execute(report, parsed.values());
        return new TabularResult(
                report.id(),
                report.title(),
                report.description(),
                report.columns(),
                result.rows(),
                report.chart(),
                new ResultMeta(result.rows().size(), result.truncated(), Instant.now()));
    }
}