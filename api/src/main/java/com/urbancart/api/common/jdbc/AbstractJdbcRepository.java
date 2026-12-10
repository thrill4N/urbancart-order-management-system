package com.urbancart.api.common.jdbc;

import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.common.dto.QueryResult;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractJdbcRepository {
    protected static final int MAX_ROWS = 500;
    private final NamedParameterJdbcTemplate jdbc;

    protected AbstractJdbcRepository(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional(readOnly = true)
    protected QueryResult query(String sql, Map<String, ?> parameters) {
        return query(sql, parameters, MAX_ROWS);
    }

    @Transactional(readOnly = true)
    protected QueryResult query(String sql, Map<String, ?> parameters, int maxRows) {
        if (maxRows < 1 || maxRows > MAX_ROWS) {
            throw new IllegalArgumentException("Row limit is outside the supported range");
        }
        MapSqlParameterSource bound = new MapSqlParameterSource(parameters);
        bound.addValue("rowLimit", maxRows + 1);
        return jdbc.query(sql, bound, resultSet -> {
            ResultSetMetaData metadata = resultSet.getMetaData();
            List<ColumnMeta> columns = readColumns(metadata);
            List<Map<String, Object>> rows = new ArrayList<>();
            boolean truncated = false;
            while (resultSet.next()) {
                if (rows.size() == maxRows) {
                    truncated = true;
                    break;
                }
                Map<String, Object> row = new LinkedHashMap<>();
                for (int i = 1; i <= metadata.getColumnCount(); i++) {
                    row.put(metadata.getColumnLabel(i), resultSet.getObject(i));
                }
                rows.add(Collections.unmodifiableMap(row));
            }
            return new QueryResult(List.copyOf(columns), List.copyOf(rows), truncated);
        });
    }

    private List<ColumnMeta> readColumns(ResultSetMetaData metadata) throws SQLException {
        List<ColumnMeta> columns = new ArrayList<>();
        for (int i = 1; i <= metadata.getColumnCount(); i++) {
            String label = metadata.getColumnLabel(i);
            columns.add(new ColumnMeta(label, label, metadata.getColumnTypeName(i)));
        }
        return List.copyOf(columns);
    }
}