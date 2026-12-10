package com.urbancart.api.report;

import com.urbancart.api.report.impl.OrdersByStatusReport;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StartupValidatorTest {
    @Test
    void failsFastWhenRequiredPublicObjectIsUnavailable() {
        NamedParameterJdbcTemplate jdbc = mock(NamedParameterJdbcTemplate.class);
        when(jdbc.queryForList(anyString(), any(org.springframework.jdbc.core.namedparam.SqlParameterSource.class),
                org.mockito.ArgumentMatchers.eq(String.class)))
                .thenReturn(List.of());
        StartupValidator validator = new StartupValidator(
                jdbc,
                new ReportRegistry(List.of(new OrdersByStatusReport())));

        assertThrows(IllegalStateException.class, () -> validator.run(new DefaultApplicationArguments()));
    }
}