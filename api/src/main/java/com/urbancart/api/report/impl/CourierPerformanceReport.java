package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class CourierPerformanceReport extends AbstractReport {
    public CourierPerformanceReport() {
        super(
                "courier-performance",
                "Courier performance",
                "Shipment volumes, actual delivery times and on-time delivery rates.",
                """
                        SELECT courier_id, courier_name, promised_days, shipments,
                               delivered, avg_actual_days, on_time_pct
                        FROM public.v_courier_performance
                        ORDER BY on_time_pct DESC NULLS LAST, courier_name
                        """,
                List.of(
                        new ColumnMeta("courier_id", "Courier ID", "integer"),
                        new ColumnMeta("courier_name", "Courier", "string"),
                        new ColumnMeta("promised_days", "Promised days", "integer"),
                        new ColumnMeta("shipments", "Shipments", "integer"),
                        new ColumnMeta("delivered", "Delivered", "integer"),
                        new ColumnMeta("avg_actual_days", "Average days", "number"),
                        new ColumnMeta("on_time_pct", "On time (%)", "number")),
                new ChartSpec("bar", "courier_name", "on_time_pct", null),
                Set.of("v_courier_performance"));
    }
}