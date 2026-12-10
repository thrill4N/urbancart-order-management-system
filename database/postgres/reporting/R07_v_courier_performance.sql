CREATE OR REPLACE VIEW public.v_courier_performance AS
SELECT courier.courier_id,
       courier.courier_name,
       courier.avg_delivery_days AS promised_days,
       count(shipment.shipment_id) AS shipments,
       count(shipment.delivery_date) AS delivered,
       round(avg(shipment.delivery_date - shipment.shipment_date), 1) AS avg_actual_days,
       round(
           100.0 * sum(
               CASE
                   WHEN shipment.delivery_date - shipment.shipment_date <= courier.avg_delivery_days
                   THEN 1 ELSE 0
               END
           )::numeric / nullif(count(shipment.delivery_date), 0),
           1
       ) AS on_time_pct
FROM public.courier courier
LEFT JOIN public.shipment shipment
  ON shipment.courier_id = courier.courier_id
GROUP BY courier.courier_id, courier.courier_name, courier.avg_delivery_days;