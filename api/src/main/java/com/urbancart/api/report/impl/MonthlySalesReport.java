package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import com.urbancart.api.param.DateParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class MonthlySalesReport extends AbstractReport {
    public MonthlySalesReport() {
        super(
                "monthly-sales",
                "Monthly sales",
                "Confirmed sales totals, average order value and month-over-month change.",
                """
                        SELECT sales_month, orders_count, revenue, avg_order_value,
                               running_revenue, mom_growth_pct
                        FROM public.v_monthly_sales
                        WHERE sales_month >= coalesce(:fromDate, DATE '0001-01-01')
                          AND sales_month <= coalesce(:toDate, DATE '9999-12-31')
                        ORDER BY sales_month
                        """,
                List.of(
                        new DateParam("fromDate", "From month", false),
                        new DateParam("toDate", "To month", false)),
                List.of(
                        new ColumnMeta("sales_month", "Month", "date"),
                        new ColumnMeta("orders_count", "Orders", "integer"),
                        new ColumnMeta("revenue", "Revenue", "number"),
                        new ColumnMeta("avg_order_value", "Average order value", "number"),
                        new ColumnMeta("running_revenue", "Running revenue", "number"),
                        new ColumnMeta("mom_growth_pct", "Month-over-month growth (%)", "number")),
                new ChartSpec("line", "sales_month", "revenue", null),
                Set.of("v_monthly_sales"));
    }
}