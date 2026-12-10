package com.urbancart.api.common.dto;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record TabularResult(
        String id,
        String title,
        String description,
        List<ColumnMeta> columns,
        List<Map<String, Object>> rows,
        ChartSpec chart,
        ResultMeta meta) {
    public TabularResult {
        columns = List.copyOf(columns);
        rows = rows.stream()
                .map(row -> Collections.unmodifiableMap(new LinkedHashMap<>(row)))
                .toList();
    }
}