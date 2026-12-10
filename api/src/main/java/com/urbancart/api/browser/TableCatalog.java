package com.urbancart.api.browser;

import com.urbancart.api.common.dto.ColumnMeta;
import com.urbancart.api.common.exception.TableNotFoundException;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class TableCatalog {
    public record TableDefinition(String id, String title, String tableName, List<ColumnMeta> columns) {
        public TableDefinition {
            columns = List.copyOf(columns);
        }

        public ColumnMeta column(String key) {
            return columns.stream()
                    .filter(column -> column.key().equals(key))
                    .findFirst()
                    .orElseThrow(() -> new com.urbancart.api.common.exception.InvalidParameterException(
                            "Column '" + key + "' is not available for this table."));
        }
    }

    private final Map<String, TableDefinition> tables;

    public TableCatalog() {
        Map<String, TableDefinition> allowed = new LinkedHashMap<>();
        add(allowed, "products", "Products", "product",
                column("product_id", "Product ID", "integer"),
                column("sku", "SKU", "string"),
                column("product_name", "Product", "string"),
                column("category_id", "Category ID", "integer"),
                column("unit_price", "Unit price", "number"),
                column("stock_quantity", "On hand", "integer"),
                column("reorder_level", "Reorder level", "integer"),
                column("is_active", "Active", "string"));
        add(allowed, "categories", "Categories", "category",
                column("category_id", "Category ID", "integer"),
                column("parent_category_id", "Parent ID", "integer"),
                column("category_name", "Category", "string"),
                column("description", "Description", "string"));
        add(allowed, "orders", "Orders", "orders",
                column("order_id", "Order ID", "integer"),
                column("order_date", "Order date", "datetime"),
                column("order_status", "Status", "string"),
                column("total_amount", "Total amount", "number"));
        add(allowed, "payments", "Payments", "payment",
                column("payment_id", "Payment ID", "integer"),
                column("order_id", "Order ID", "integer"),
                column("payment_date", "Payment date", "datetime"),
                column("payment_method", "Method", "string"),
                column("amount", "Amount", "number"),
                column("payment_status", "Status", "string"));
        add(allowed, "shipments", "Shipments", "shipment",
                column("shipment_id", "Shipment ID", "integer"),
                column("order_id", "Order ID", "integer"),
                column("courier_id", "Courier ID", "integer"),
                column("shipment_date", "Shipment date", "date"),
                column("delivery_status", "Status", "string"),
                column("delivery_date", "Delivery date", "date"),
                column("tracking_number", "Tracking number", "string"));
        add(allowed, "returns", "Returns", "product_return",
                column("return_id", "Return ID", "integer"),
                column("order_item_id", "Order item ID", "integer"),
                column("return_date", "Return date", "date"),
                column("reason", "Reason", "string"),
                column("quantity", "Quantity", "integer"),
                column("refund_amount", "Refund amount", "number"),
                column("status", "Status", "string"));
        add(allowed, "order-status-history", "Order status history", "order_status_history",
                column("history_id", "Event ID", "integer"),
                column("order_id", "Order ID", "integer"),
                column("old_status", "Previous status", "string"),
                column("new_status", "New status", "string"),
                column("changed_at", "Changed at", "datetime"));
        tables = java.util.Collections.unmodifiableMap(allowed);
    }

    public List<TableDefinition> all() {
        return List.copyOf(tables.values());
    }

    public TableDefinition get(String id) {
        TableDefinition table = tables.get(id);
        if (table == null) {
            throw new TableNotFoundException(id);
        }
        return table;
    }

    private static void add(
            Map<String, TableDefinition> tables,
            String id,
            String title,
            String tableName,
            ColumnMeta... columns) {
        tables.put(id, new TableDefinition(id, title, tableName, List.of(columns)));
    }

    private static ColumnMeta column(String key, String label, String type) {
        return new ColumnMeta(key, label, type);
    }
}