package com.urbancart.api.browser;

import com.urbancart.api.common.dto.QueryResult;
import com.urbancart.api.common.jdbc.AbstractJdbcRepository;
import com.urbancart.api.common.jdbc.SqlIdentifierHelper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;

@Repository
public class TableQueryRepository extends AbstractJdbcRepository {
    public TableQueryRepository(NamedParameterJdbcTemplate jdbc) {
        super(jdbc);
    }

    @Transactional(readOnly = true)
    public QueryResult find(
            TableCatalog.TableDefinition table,
            String sortColumn,
            boolean descending,
            SqlWhereBuilder.WhereClause where,
            int pageSize,
            long offset) {
        String columns = table.columns().stream()
                .map(column -> SqlIdentifierHelper.quote(column.key()))
                .collect(java.util.stream.Collectors.joining(", "));
        Map<String, Object> parameters = new LinkedHashMap<>(where.parameters());
        parameters.put("offset", offset);
        String sql = "SELECT " + columns
                + " FROM \"public\"." + SqlIdentifierHelper.quote(table.tableName())
                + where.sql()
                + " ORDER BY " + SqlIdentifierHelper.quote(sortColumn)
                + (descending ? " DESC" : " ASC")
                + " LIMIT :rowLimit OFFSET :offset";
        return query(sql, parameters, pageSize);
    }
}