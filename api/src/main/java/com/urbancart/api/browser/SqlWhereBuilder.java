package com.urbancart.api.browser;

import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.common.jdbc.SqlIdentifierHelper;
import com.urbancart.api.common.exception.InvalidParameterException;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class SqlWhereBuilder {
    public record WhereClause(String sql, Map<String, Object> parameters) {
        public WhereClause {
            parameters = Map.copyOf(parameters);
        }
    }

    public WhereClause build(TableCatalog.TableDefinition table, List<FilterSpec> filters) {
        List<String> conditions = new ArrayList<>();
        Map<String, Object> parameters = new LinkedHashMap<>();
        for (int i = 0; i < filters.size(); i++) {
            FilterSpec filter = filters.get(i);
            ColumnMeta column = table.column(filter.column());
            String identifier = SqlIdentifierHelper.quote(column.key());
            String parameter = "filter" + i;
            Object value = typedValue(column, filter);
            switch (filter.operator()) {
                case EQ -> conditions.add(identifier + " = :" + parameter);
                case CONTAINS -> conditions.add(identifier + " ILIKE :" + parameter + " ESCAPE E'\\\\'");
                case GT -> conditions.add(identifier + " > :" + parameter);
                case GTE -> conditions.add(identifier + " >= :" + parameter);
                case LT -> conditions.add(identifier + " < :" + parameter);
                case LTE -> conditions.add(identifier + " <= :" + parameter);
                case IN -> conditions.add(identifier + " IN (:" + parameter + ")");
            }
            parameters.put(parameter, value);
        }
        return new WhereClause(
                conditions.isEmpty() ? "" : " WHERE " + String.join(" AND ", conditions),
                parameters);
    }

    private Object typedValue(ColumnMeta column, FilterSpec filter) {
        if (filter.operator() == FilterOperator.CONTAINS) {
            requireString(column);
            return "%" + escapeLike(filter.value()) + "%";
        }
        if (filter.operator() == FilterOperator.IN) {
            List<String> values = List.of(filter.value().split(",", -1));
            if (values.stream().anyMatch(String::isBlank) || values.size() > 50) {
                throw new InvalidParameterException("IN filters require between 1 and 50 non-empty values.");
            }
            return values.stream().map(value -> parseValue(column, value)).toList();
        }
        if (filter.operator() != FilterOperator.EQ && !isOrdered(column)) {
            throw new InvalidParameterException("Range operators require a numeric or date column.");
        }
        return parseValue(column, filter.value());
    }

    private Object parseValue(ColumnMeta column, String value) {
        try {
            return switch (column.type()) {
                case "integer" -> Long.valueOf(value);
                case "number" -> new BigDecimal(value);
                case "date" -> LocalDate.parse(value);
                case "datetime" -> OffsetDateTime.parse(value);
                default -> value;
            };
        } catch (NumberFormatException | java.time.format.DateTimeParseException exception) {
            throw new InvalidParameterException("Filter value does not match the column type.");
        }
    }

    private void requireString(ColumnMeta column) {
        if (!"string".equals(column.type())) {
            throw new InvalidParameterException("Contains filters require a text column.");
        }
    }

    private boolean isOrdered(ColumnMeta column) {
        return List.of("integer", "number", "date", "datetime").contains(column.type());
    }

    private String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}