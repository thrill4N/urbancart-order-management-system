# Database architecture

The application targets the existing PostgreSQL `public` schema. The inventory confirmed
these base tables: `category`, `courier`, `customer`, `department`, `employee`, `order_item`,
`order_status_history`, `orders`, `payment`, `product`, `product_return`, `purchase_order`,
`purchase_order_item`, `shipment`, `stock_movement`, and `supplier`.

The existing reporting views include `v_monthly_sales`, `v_low_stock`,
`v_courier_performance`, and `v_sales_by_category`, among others. The API reuses those
database-owned calculations where applicable and reads only the columns needed for the
remaining reports. The SQL files under `database/postgres/reporting/` define optional
additional views; they are not migrations and are not executed at application startup.

Database connections use the `SUPABASE_DB_URL`, `SUPABASE_DB_USER`, and
`SUPABASE_DB_PASSWORD` settings. Keep credentials outside source control. A dedicated
read-only database role is recommended; the grant script is deliberately separate from
application startup and requires DBA review and provisioning.