package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class RecentActivityReport extends AbstractReport {
    public RecentActivityReport() {
        super(
                "recent-activity",
                "Recent order activity",
                "Latest order status transitions recorded by the database.",
                """
                        SELECT history_id, order_id, old_status, new_status, changed_at
                        FROM public.order_status_history
                        ORDER BY changed_at DESC, history_id DESC
                        """,
                List.of(
                        new ColumnMeta("history_id", "Event ID", "integer"),
                        new ColumnMeta("order_id", "Order ID", "integer"),
                        new ColumnMeta("old_status", "Previous status", "string"),
                        new ColumnMeta("new_status", "New status", "string"),
                        new ColumnMeta("changed_at", "Changed at", "datetime")),
                new ChartSpec("table", null, null, null),
                Set.of("order_status_history"));
    }
}