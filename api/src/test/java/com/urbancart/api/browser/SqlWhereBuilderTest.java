package com.urbancart.api.browser;

import com.urbancart.api.common.exception.InvalidParameterException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SqlWhereBuilderTest {
    private final TableCatalog catalog = new TableCatalog();
    private final SqlWhereBuilder builder = new SqlWhereBuilder();

    @Test
    void bindsFilterValuesAndEscapesLikeWildcards() {
        var product = catalog.get("products");
        var where = builder.build(
                product,
                List.of(new FilterSpec("product_name", FilterOperator.CONTAINS, "x%_';DROP TABLE")));

        assertEquals(" WHERE \"product_name\" ILIKE :filter0 ESCAPE E'\\\\'", where.sql());
        assertEquals("%x\\%\\_';DROP TABLE%", where.parameters().get("filter0"));
        assertFalse(where.sql().contains("DROP TABLE"));
    }

    @Test
    void permitsOnlyDeclaredColumnsAndValidOperatorsForTheirTypes() {
        var product = catalog.get("products");
        assertThrows(InvalidParameterException.class,
                () -> builder.build(product, List.of(new FilterSpec("cost_price", FilterOperator.EQ, "1"))));
        assertThrows(InvalidParameterException.class,
                () -> builder.build(product, List.of(new FilterSpec("product_name", FilterOperator.GT, "x"))));
    }
}