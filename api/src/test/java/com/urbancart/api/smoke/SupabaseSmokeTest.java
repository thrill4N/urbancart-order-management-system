package com.urbancart.api.smoke;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@EnabledIfSystemProperty(named = "urbancart.smoke", matches = "true")
class SupabaseSmokeTest {
    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @Transactional(readOnly = true)
    void connectsAndRunsReadOnlySelectOne() {
        assertEquals(1, jdbc.queryForObject("SELECT 1", Integer.class));
    }
}