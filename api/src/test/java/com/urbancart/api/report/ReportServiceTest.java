package com.urbancart.api.report;

import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.common.dto.QueryResult;
import com.urbancart.api.report.impl.OrdersByStatusReport;
import com.urbancart.api.report.impl.MonthlySalesReport;
import com.urbancart.api.param.ParamParser;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReportServiceTest {
    @Test
    void returnsStatusReportWithColumnsRowsAndMetadata() {
        Report report = new OrdersByStatusReport();
        ReportRegistry registry = new ReportRegistry(List.of(report));
        ReportQueryRepository repository = mock(ReportQueryRepository.class);
        Map<String, Object> row = Map.of("status", "Shipped", "order_count", 3);
        when(repository.execute(report, Map.of())).thenReturn(new QueryResult(
                List.of(new ColumnMeta("status", "Status", "varchar")),
                List.of(row),
                false));

        var result = new ReportService(registry, repository, new ParamParser()).run("orders-by-status");

        assertEquals("orders-by-status", result.id());
        assertEquals(List.of(row), result.rows());
        assertEquals(1, result.meta().rowCount());
        assertFalse(result.meta().truncated());
        assertEquals("status", result.chart().x());
    }

    @Test
    void parsesMonthlySalesDatesBeforeBindingReportQuery() {
        Report report = new MonthlySalesReport();
        ReportRegistry registry = new ReportRegistry(List.of(report));
        ReportQueryRepository repository = mock(ReportQueryRepository.class);
        when(repository.execute(eq(report), argThat(values ->
                LocalDate.of(2026, 1, 1).equals(values.get("fromDate"))
                        && LocalDate.of(2026, 1, 31).equals(values.get("toDate")))))
                .thenReturn(new QueryResult(List.of(), List.of(), false));

        new ReportService(registry, repository, new ParamParser()).run(
                "monthly-sales",
                Map.of("fromDate", List.of("2026-01-01"), "toDate", List.of("2026-01-31")));

        verify(repository).execute(eq(report), argThat(values ->
                LocalDate.of(2026, 1, 1).equals(values.get("fromDate"))
                        && LocalDate.of(2026, 1, 31).equals(values.get("toDate"))));
    }
}