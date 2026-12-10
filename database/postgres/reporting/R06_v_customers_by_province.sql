CREATE OR REPLACE VIEW public.v_customers_by_province AS
SELECT customer.province,
       count(*) AS customer_count,
       count(order_row.order_id) AS order_count,
       coalesce(sum(order_row.total_amount), 0) AS order_value
FROM public.customer customer
LEFT JOIN public.orders order_row
  ON order_row.customer_id = customer.customer_id
GROUP BY customer.province;