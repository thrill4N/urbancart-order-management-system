package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class TopProductsReport extends AbstractReport {
    public TopProductsReport() {
        super(
                "top-products",
                "Top products",
                "Products ranked by revenue from orders with confirmed payments.",
                """
                        SELECT product.product_id,
                               product.sku,
                               product.product_name,
                               sum(item.quantity) AS units_sold,
                               sum(item.quantity::numeric * item.unit_price) AS revenue
                        FROM public.order_item item
                        JOIN public.product product
                          ON product.product_id = item.product_id
                        WHERE EXISTS (
                            SELECT 1
                            FROM public.payment payment
                            WHERE payment.order_id = item.order_id
                              AND payment.payment_status = 'Confirmed'
                        )
                        GROUP BY product.product_id, product.sku, product.product_name
                        ORDER BY revenue DESC, product.product_name
                        """,
                List.of(
                        new ColumnMeta("product_id", "Product ID", "integer"),
                        new ColumnMeta("sku", "SKU", "string"),
                        new ColumnMeta("product_name", "Product", "string"),
                        new ColumnMeta("units_sold", "Units sold", "integer"),
                        new ColumnMeta("revenue", "Revenue", "number")),
                new ChartSpec("bar", "product_name", "revenue", null),
                Set.of("order_item", "payment", "product"));
    }
}