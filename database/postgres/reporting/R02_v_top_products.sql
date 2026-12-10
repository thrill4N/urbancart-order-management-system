CREATE OR REPLACE VIEW public.v_top_products AS
SELECT p.product_id,
       p.sku,
       p.product_name,
       sum(oi.quantity) AS units_sold,
       sum(oi.quantity::numeric * oi.unit_price) AS revenue,
       rank() OVER (
           ORDER BY sum(oi.quantity::numeric * oi.unit_price) DESC
       ) AS revenue_rank
FROM public.order_item oi
JOIN public.product p
  ON p.product_id = oi.product_id
WHERE EXISTS (
    SELECT 1
    FROM public.payment pay
    WHERE pay.order_id = oi.order_id
      AND pay.payment_status = 'Confirmed'
)
GROUP BY p.product_id, p.sku, p.product_name;