-- Provision the NOLOGIN role separately, then run this script as an owner of
-- the listed public objects. Do not grant the role to anon or authenticated.
GRANT USAGE ON SCHEMA public TO urbancart_api;

GRANT SELECT ON TABLE
    public.v_monthly_sales,
    public.v_top_products,
    public.v_revenue_by_category,
    public.v_sales_by_category,
    public.v_orders_by_status,
    public.v_low_stock,
    public.v_customers_by_province,
    public.v_courier_performance,
    public.v_returns_by_reason,
    public.v_category_tree,
    public.v_recent_activity
TO urbancart_api;

GRANT SELECT (order_id, order_date, order_status, total_amount)
    ON TABLE public.orders TO urbancart_api;
GRANT SELECT (order_id, product_id, quantity, unit_price)
    ON TABLE public.order_item TO urbancart_api;
GRANT SELECT (order_id, payment_status)
    ON TABLE public.payment TO urbancart_api;
GRANT SELECT (product_id, sku, product_name, cost_price, unit_price, category_id,
              stock_quantity, reorder_level, is_active)
    ON TABLE public.product TO urbancart_api;
GRANT SELECT (category_id, parent_category_id, category_name, description)
    ON TABLE public.category TO urbancart_api;
GRANT SELECT (province, customer_id)
    ON TABLE public.customer TO urbancart_api;
GRANT SELECT (courier_id, courier_name, avg_delivery_days)
    ON TABLE public.courier TO urbancart_api;
GRANT SELECT (shipment_id, order_id, courier_id, shipment_date, delivery_status, delivery_date,
              tracking_number)
    ON TABLE public.shipment TO urbancart_api;
GRANT SELECT (payment_id, payment_date, payment_method, amount)
    ON TABLE public.payment TO urbancart_api;
GRANT SELECT (return_id, order_item_id, return_date, reason, quantity, refund_amount, status)
    ON TABLE public.product_return TO urbancart_api;
GRANT SELECT (history_id, order_id, old_status, new_status, changed_at)
    ON TABLE public.order_status_history TO urbancart_api;
GRANT SELECT (customer_id)
    ON TABLE public.orders TO urbancart_api;