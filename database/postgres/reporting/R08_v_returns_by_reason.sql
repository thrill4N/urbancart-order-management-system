CREATE OR REPLACE VIEW public.v_returns_by_reason AS
SELECT reason,
       count(*) AS return_count,
       sum(quantity) AS units_returned,
       sum(refund_amount) AS refund_amount
FROM public.product_return
GROUP BY reason;