package com.urbancart.api.report;

import com.urbancart.api.common.exception.ReportNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ReportRegistry {
    private final Map<String, Report> reports;

    public ReportRegistry(List<Report> reportDefinitions) {
        Map<String, Report> registered = new LinkedHashMap<>();
        for (Report report : reportDefinitions) {
            if (registered.putIfAbsent(report.id(), report) != null) {
                throw new IllegalStateException("Duplicate report identifier: " + report.id());
            }
        }
        reports = Collections.unmodifiableMap(registered);
    }

    public Collection<Report> all() {
        return reports.values();
    }

    public Report get(String id) {
        Report report = reports.get(id);
        if (report == null) {
            throw new ReportNotFoundException(id);
        }
        return report;
    }
}