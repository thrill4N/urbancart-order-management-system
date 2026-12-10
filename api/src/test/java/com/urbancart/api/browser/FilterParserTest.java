package com.urbancart.api.browser;

import com.urbancart.api.common.exception.InvalidParameterException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilterParserTest {
    private final FilterParser parser = new FilterParser();

    @Test
    void parsesBoundedFilterSyntax() {
        assertEquals(
                List.of(new FilterSpec("product_name", FilterOperator.CONTAINS, "tea:green")),
                parser.parse(List.of("product_name:contains:tea:green")));
    }

    @Test
    void rejectsMalformedAndExcessiveFilters() {
        assertThrows(InvalidParameterException.class, () -> parser.parse(List.of("product_name")));
        assertThrows(InvalidParameterException.class,
                () -> parser.parse(List.of("product_name:eq:" + "x".repeat(513))));
        assertThrows(InvalidParameterException.class,
                () -> parser.parse(java.util.Collections.nCopies(21, "sku:eq:a")));
    }
}