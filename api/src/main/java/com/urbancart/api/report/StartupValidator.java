package com.urbancart.api.report;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@ConditionalOnProperty(name = "urbancart.startup-validation.enabled", havingValue = "true", matchIfMissing = true)
public class StartupValidator implements ApplicationRunner {
    private final NamedParameterJdbcTemplate jdbc;
    private final ReportRegistry registry;

    public StartupValidator(NamedParameterJdbcTemplate jdbc, ReportRegistry registry) {
        this.jdbc = jdbc;
        this.registry = registry;
    }

    @Override
    @Transactional(readOnly = true)
    public void run(ApplicationArguments args) {
        Set<String> expected = registry.all().stream()
                .flatMap(report -> report.requiredObjects().stream())
                .collect(Collectors.toSet());
        Set<String> available = new HashSet<>(jdbc.queryForList(
                """
                        SELECT table_name
                        FROM information_schema.tables
                        WHERE table_schema = 'public'
                          AND table_name IN (:names)
                        """,
                new MapSqlParameterSource("names", expected),
                String.class));
        expected.removeAll(available);
        if (!expected.isEmpty()) {
            throw new IllegalStateException("Required public database objects are unavailable: " + expected);
        }
    }
}