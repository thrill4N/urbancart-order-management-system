package com.urbancart.api.report;

import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.common.dto.QueryResult;
import com.urbancart.api.report.impl.OrdersByStatusReport;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReportControllerTest {
    @Test
    void servesReportDataThroughApi() throws Exception {
        Report report = new OrdersByStatusReport();
        ReportRegistry registry = new ReportRegistry(List.of(report));
        ReportQueryRepository repository = mock(ReportQueryRepository.class);
        when(repository.execute(report, java.util.Map.of())).thenReturn(new QueryResult(
                List.of(new ColumnMeta("status", "Status", "varchar")),
                List.of(Map.of("status", "Shipped")),
                false));
        ReportService service = new ReportService(registry, repository, new com.urbancart.api.param.ParamParser());
        MockMvc mockMvc = MockMvcBuilders
                .standaloneSetup(new ReportController(service))
                .build();

        mockMvc.perform(get("/api/v1/reports/orders-by-status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("orders-by-status"))
                .andExpect(jsonPath("$.rows[0].status").value("Shipped"));
    }
}