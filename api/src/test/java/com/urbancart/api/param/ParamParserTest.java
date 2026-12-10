package com.urbancart.api.param;

import com.urbancart.api.common.exception.InvalidParameterException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParamParserTest {
    private final ParamParser parser = new ParamParser();

    @Test
    void parsesBoundedValuesIntoTypedParameters() {
        var values = parser.parse(
                List.of(
                        new NumberParam("limit", "Limit", false, null, null),
                        new DateRangeParam("period", "Period", false, "from", "to")),
                Map.of("limit", List.of("12.5"), "from", List.of("2026-01-01"), "to", List.of("2026-01-31")));

        assertEquals(12.5, ((java.math.BigDecimal) values.get("limit")).doubleValue());
        assertEquals(LocalDate.of(2026, 1, 1), values.get("from"));
        assertEquals(LocalDate.of(2026, 1, 31), values.get("to"));
    }

    @Test
    void rejectsUnknownParametersAndIncompleteDateRanges() {
        assertThrows(InvalidParameterException.class,
                () -> parser.parse(List.of(), Map.of("rawSql", List.of("select 1"))));
        assertThrows(InvalidParameterException.class,
                () -> parser.parse(
                        List.of(new DateRangeParam("period", "Period", false, "from", "to")),
                        Map.of("from", List.of("2026-01-01"))));
    }

    @Test
    void rejectsValuesOutsideDeclaredOptions() {
        assertThrows(InvalidParameterException.class,
                () -> parser.parse(
                        List.of(new SelectParam("status", "Status", false, List.of("Open", "Closed"))),
                        Map.of("status", List.of("Pending"))));
    }
}