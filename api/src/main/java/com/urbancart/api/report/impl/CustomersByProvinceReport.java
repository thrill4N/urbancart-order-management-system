package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class CustomersByProvinceReport extends AbstractReport {
    public CustomersByProvinceReport() {
        super(
                "customers-by-province",
                "Customers by province",
                "Registered customers and their order counts grouped by province.",
                """
                        SELECT customer.province,
                               count(DISTINCT customer.customer_id) AS customer_count,
                               count(order_row.order_id) AS order_count
                        FROM public.customer customer
                        LEFT JOIN public.orders order_row
                          ON order_row.customer_id = customer.customer_id
                        GROUP BY customer.province
                        ORDER BY customer_count DESC, customer.province
                        """,
                List.of(
                        new ColumnMeta("province", "Province", "string"),
                        new ColumnMeta("customer_count", "Customers", "integer"),
                        new ColumnMeta("order_count", "Orders", "integer")),
                new ChartSpec("bar", "province", "customer_count", null),
                Set.of("customer", "orders"));
    }
}