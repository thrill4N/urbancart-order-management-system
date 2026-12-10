package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class OrdersByStatusReport extends AbstractReport {
    public OrdersByStatusReport() {
        super(
                "orders-by-status",
                "Orders by status",
                "Order counts and total value grouped by the current order status.",
                """
                        SELECT o.order_status AS status,
                               COUNT(*) AS order_count,
                               COALESCE(SUM(o.total_amount), 0) AS total_amount
                        FROM public.orders o
                        GROUP BY o.order_status
                        ORDER BY order_count DESC, status
                        """,
                List.of(
                        new ColumnMeta("status", "Status", "string"),
                        new ColumnMeta("order_count", "Orders", "integer"),
                        new ColumnMeta("total_amount", "Total amount", "number")),
                new ChartSpec("bar", "status", "order_count", null),
                Set.of("orders"));
    }
}