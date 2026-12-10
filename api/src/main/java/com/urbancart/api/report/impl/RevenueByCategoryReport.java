package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class RevenueByCategoryReport extends AbstractReport {
    public RevenueByCategoryReport() {
        super(
                "revenue-by-category",
                "Revenue by category",
                "Sales, gross profit and margin grouped by product category.",
                """
                        SELECT top_category, category_name, units_sold, revenue,
                               gross_profit, margin_pct
                        FROM public.v_sales_by_category
                        ORDER BY revenue DESC, category_name
                        """,
                List.of(
                        new ColumnMeta("top_category", "Top category", "string"),
                        new ColumnMeta("category_name", "Category", "string"),
                        new ColumnMeta("units_sold", "Units sold", "integer"),
                        new ColumnMeta("revenue", "Revenue", "number"),
                        new ColumnMeta("gross_profit", "Gross profit", "number"),
                        new ColumnMeta("margin_pct", "Margin (%)", "number")),
                new ChartSpec("bar", "category_name", "revenue", null),
                Set.of("v_sales_by_category"));
    }
}