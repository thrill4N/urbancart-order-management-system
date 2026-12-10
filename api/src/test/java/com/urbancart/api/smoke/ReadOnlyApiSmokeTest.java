package com.urbancart.api.smoke;

import com.urbancart.api.browser.TableBrowserService;
import com.urbancart.api.report.ReportService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@EnabledIfSystemProperty(named = "urbancart.smoke", matches = "true")
class ReadOnlyApiSmokeTest {
    @Autowired
    private ReportService reports;

    @Autowired
    private TableBrowserService tables;

    @Test
    void executesRegisteredReportsAndAllowlistedTablePages() {
        List<Map<String, Object>> definitions = reports.listReports();
        assertEqualsTenReports(definitions.size());
        for (Map<String, Object> definition : definitions) {
            var result = reports.run((String) definition.get("id"));
            assertNotNull(result.columns());
            assertTrue(result.rows().size() <= 500);
        }
        for (var table : tables.listTables()) {
            var result = tables.query(table.id(), 0, 1, null, null, List.of());
            assertNotNull(result.columns());
            assertTrue(result.rows().size() <= 1);
        }
    }

    private void assertEqualsTenReports(int count) {
        assertTrue(count == 10, "The report catalog should contain all ten registered reports.");
    }
}
