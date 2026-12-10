package com.urbancart.api.report.impl;

import com.urbancart.api.common.dto.ChartSpec;
import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.report.AbstractReport;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class CategoryTreeReport extends AbstractReport {
    public CategoryTreeReport() {
        super(
                "category-tree",
                "Category hierarchy",
                "Category paths from root categories; cycle guards prevent recursive loops.",
                """
                        WITH RECURSIVE tree AS (
                            SELECT category_id, parent_category_id, category_name, 0 AS depth,
                                   ARRAY[category_id] AS id_path,
                                   ARRAY[category_name::text] AS name_path
                            FROM public.category
                            WHERE parent_category_id IS NULL
                            UNION ALL
                            SELECT child.category_id, child.parent_category_id,
                                   child.category_name, parent.depth + 1,
                                   parent.id_path || child.category_id,
                                   parent.name_path || child.category_name::text
                            FROM public.category child
                            JOIN tree parent
                              ON child.parent_category_id = parent.category_id
                            WHERE NOT child.category_id = ANY(parent.id_path)
                        )
                        SELECT category_id, parent_category_id, category_name, depth,
                               array_to_string(name_path, ' / ') AS category_path
                        FROM tree
                        ORDER BY name_path
                        """,
                List.of(
                        new ColumnMeta("category_id", "Category ID", "integer"),
                        new ColumnMeta("parent_category_id", "Parent ID", "integer"),
                        new ColumnMeta("category_name", "Category", "string"),
                        new ColumnMeta("depth", "Depth", "integer"),
                        new ColumnMeta("category_path", "Path", "string")),
                new ChartSpec("table", null, null, null),
                Set.of("category"));
    }
}