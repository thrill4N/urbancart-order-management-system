CREATE OR REPLACE VIEW public.v_recent_activity AS
SELECT history_id,
       order_id,
       old_status,
       new_status,
       changed_at
FROM public.order_status_history;