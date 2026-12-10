CREATE OR REPLACE VIEW public.v_orders_by_status AS
SELECT order_status AS status,
       count(*) AS order_count,
       coalesce(sum(total_amount), 0) AS total_amount
FROM public.orders
GROUP BY order_status;