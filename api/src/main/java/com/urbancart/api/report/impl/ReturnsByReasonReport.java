package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class ReturnsByReasonReport extends AbstractReport {
    public ReturnsByReasonReport() {
        super(
                "returns-by-reason",
                "Returns by reason",
                "Returned units and refund amounts grouped by the recorded return reason.",
                """
                        SELECT reason, count(*) AS return_count,
                               sum(quantity) AS units_returned,
                               sum(refund_amount) AS refund_amount
                        FROM public.product_return
                        GROUP BY reason
                        ORDER BY return_count DESC, reason
                        """,
                List.of(
                        new ColumnMeta("reason", "Reason", "string"),
                        new ColumnMeta("return_count", "Returns", "integer"),
                        new ColumnMeta("units_returned", "Units", "integer"),
                        new ColumnMeta("refund_amount", "Refund amount", "number")),
                new ChartSpec("bar", "reason", "return_count", null),
                Set.of("product_return"));
    }
}