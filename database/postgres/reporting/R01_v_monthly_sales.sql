CREATE OR REPLACE VIEW public.v_monthly_sales AS
SELECT date_trunc('month', o.order_date)::date AS sales_month,
       count(*) AS orders_count,
       sum(o.total_amount) AS revenue,
       round(avg(o.total_amount), 2) AS avg_order_value,
       sum(sum(o.total_amount)) OVER (
           ORDER BY date_trunc('month', o.order_date)::date
       ) AS running_revenue,
       round(
           100.0 * (
               sum(o.total_amount) -
               lag(sum(o.total_amount)) OVER (
                   ORDER BY date_trunc('month', o.order_date)::date
               )
           ) / nullif(
               lag(sum(o.total_amount)) OVER (
                   ORDER BY date_trunc('month', o.order_date)::date
               ),
               0
           ),
           1
       ) AS mom_growth_pct
FROM public.orders o
WHERE EXISTS (
    SELECT 1
    FROM public.payment p
    WHERE p.order_id = o.order_id
      AND p.payment_status = 'Confirmed'
)
GROUP BY date_trunc('month', o.order_date)::date;