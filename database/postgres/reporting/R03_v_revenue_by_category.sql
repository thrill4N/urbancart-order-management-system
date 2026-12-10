CREATE OR REPLACE VIEW public.v_revenue_by_category AS
SELECT coalesce(parent.category_name, category.category_name) AS top_category,
       category.category_name,
       sum(item.quantity) AS units_sold,
       sum(item.quantity::numeric * item.unit_price) AS revenue,
       sum(item.quantity::numeric * (item.unit_price - product.cost_price)) AS gross_profit,
       round(
           100.0 * sum(item.quantity::numeric * (item.unit_price - product.cost_price))
           / nullif(sum(item.quantity::numeric * item.unit_price), 0),
           1
       ) AS margin_pct
FROM public.order_item item
JOIN public.product product
  ON product.product_id = item.product_id
JOIN public.category category
  ON category.category_id = product.category_id
LEFT JOIN public.category parent
  ON parent.category_id = category.parent_category_id
WHERE EXISTS (
    SELECT 1
    FROM public.payment payment
    WHERE payment.order_id = item.order_id
      AND payment.payment_status = 'Confirmed'
)
GROUP BY coalesce(parent.category_name, category.category_name), category.category_name;