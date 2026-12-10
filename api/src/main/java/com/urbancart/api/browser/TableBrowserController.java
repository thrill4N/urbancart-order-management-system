package com.urbancart.api.browser;

import com.urbancart.api.common.dto.TabularResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tables")
public class TableBrowserController {
    private final TableBrowserService service;

    public TableBrowserController(TableBrowserService service) {
        this.service = service;
    }

    @GetMapping
    public List<TableSummary> listTables() {
        return service.listTables().stream()
                .map(table -> new TableSummary(table.id(), table.title(), table.columns()))
                .toList();
    }

    @GetMapping("/{tableId}")
    public TabularResult query(
            @PathVariable String tableId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction,
            @RequestParam(name = "filter", required = false) List<String> filters) {
        return service.query(tableId, page, size, sort, direction,
                filters == null ? List.of() : filters);
    }

    public record TableSummary(
            String id,
            String title,
            List<com.urbancart.api.common.dto.ColumnMeta> columns) {
    }
}