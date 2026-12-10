package com.urbancart.api.browser;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.common.dto.ResultMeta;
import com.urbancart.api.common.dto.TabularResult;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class TableBrowserControllerTest {
    @Test
    void exposesCatalogAndDataThroughReadOnlyEndpoints() throws Exception {
        TableBrowserService service = mock(TableBrowserService.class);
        when(service.listTables()).thenReturn(List.of(new TableCatalog().get("products")));
        when(service.query("products", 0, 25, null, null, List.of()))
                .thenReturn(new TabularResult(
                        "products",
                        "Products",
                        "Read-only table page.",
                        List.of(new ColumnMeta("product_name", "Product", "varchar")),
                        List.of(Map.of("product_name", "Tea")),
                        new ChartSpec("table", null, null, null),
                        new ResultMeta(1, false, Instant.parse("2026-01-01T00:00:00Z"))));
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new TableBrowserController(service)).build();

        mockMvc.perform(get("/api/v1/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("products"))
                .andExpect(jsonPath("$[0].tableName").doesNotExist());
        mockMvc.perform(get("/api/v1/tables/products").param("page", "0").param("size", "25"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rows[0].product_name").value("Tea"));
    }
}