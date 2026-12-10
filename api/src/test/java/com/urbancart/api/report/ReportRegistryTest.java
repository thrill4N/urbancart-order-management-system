package com.urbancart.api.report;

import com.urbancart.api.common.exception.ReportNotFoundException;
import com.urbancart.api.report.impl.OrdersByStatusReport;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportRegistryTest {
    @Test
    void registersAndFindsReportByStableIdentifier() {
        Report report = new OrdersByStatusReport();
        ReportRegistry registry = new ReportRegistry(List.of(report));

        assertEquals(report, registry.get("orders-by-status"));
        assertEquals(List.of(report), registry.all().stream().toList());
    }

    @Test
    void rejectsDuplicateReportIdentifiersAtConstruction() {
        Report report = new OrdersByStatusReport();

        assertThrows(IllegalStateException.class, () -> new ReportRegistry(List.of(report, report)));
    }

    @Test
    void reportsUnknownIdentifierAsNotFound() {
        ReportRegistry registry = new ReportRegistry(List.of(new OrdersByStatusReport()));

        assertThrows(ReportNotFoundException.class, () -> registry.get("missing"));
    }
}