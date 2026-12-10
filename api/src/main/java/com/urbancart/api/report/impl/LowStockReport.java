package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class LowStockReport extends AbstractReport {
    public LowStockReport() {
        super(
                "low-stock",
                "Low stock",
                "Active products whose current stock is below the database reorder level.",
                """
                        SELECT product_id, sku, product_name, category_name,
                               stock_quantity, reorder_level, units_below_reorder, stock_status
                        FROM public.v_low_stock
                        ORDER BY units_below_reorder DESC, product_name
                        """,
                List.of(
                        new ColumnMeta("product_id", "Product ID", "integer"),
                        new ColumnMeta("sku", "SKU", "string"),
                        new ColumnMeta("product_name", "Product", "string"),
                        new ColumnMeta("category_name", "Category", "string"),
                        new ColumnMeta("stock_quantity", "On hand", "integer"),
                        new ColumnMeta("reorder_level", "Reorder level", "integer"),
                        new ColumnMeta("units_below_reorder", "Below reorder", "integer"),
                        new ColumnMeta("stock_status", "Status", "string")),
                new ChartSpec("bar", "product_name", "stock_quantity", null),
                Set.of("v_low_stock"));
    }
}