package com.urbancart.api.report;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.param.ParamSpec;

import java.util.List;
import java.util.Set;

public abstract class AbstractReport implements Report {
    private final String id;
    private final String title;
    private final String description;
    private final String sql;
    private final List<ParamSpec> params;
    private final List<ColumnMeta> columns;
    private final ChartSpec chart;
    private final Set<String> requiredObjects;

    protected AbstractReport(
            String id,
            String title,
            String description,
            String sql,
            List<ColumnMeta> columns,
            ChartSpec chart,
            Set<String> requiredObjects) {
        this(id, title, description, sql, List.of(), columns, chart, requiredObjects);
    }

    protected AbstractReport(
            String id,
            String title,
            String description,
            String sql,
            List<ParamSpec> params,
            List<ColumnMeta> columns,
            ChartSpec chart,
            Set<String> requiredObjects) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.sql = sql;
        this.params = List.copyOf(params);
        this.columns = List.copyOf(columns);
        this.chart = chart;
        this.requiredObjects = Set.copyOf(requiredObjects);
    }

    @Override
    public final String id() {
        return id;
    }

    @Override
    public final String title() {
        return title;
    }

    @Override
    public final String description() {
        return description;
    }

    @Override
    public final String sql() {
        return sql;
    }

    @Override
    public final List<ColumnMeta> columns() {
        return columns;
    }

    @Override
    public final ChartSpec chart() {
        return chart;
    }

    @Override
    public final Set<String> requiredObjects() {
        return requiredObjects;
    }

    @Override
    public final List<ParamSpec> params() {
        return params;
    }
}