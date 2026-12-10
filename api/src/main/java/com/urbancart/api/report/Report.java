package com.urbancart.api.report;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.param.ParamSpec;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface Report {
    String id();

    String title();

    String description();

    String sql();

    List<ColumnMeta> columns();

    ChartSpec chart();

    Set<String> requiredObjects();

    List<ParamSpec> params();

    default Map<String, Object> metadata() {
        return Map.of(
                "id", id(),
                "title", title(),
                "description", description(),
                "columns", columns(),
                "chart", chart(),
                "params", params().stream().map(ParamSpec::metadata).toList());
    }
}