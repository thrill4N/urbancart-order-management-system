CREATE OR REPLACE VIEW public.v_low_stock AS
SELECT product.product_id,
       product.sku,
       product.product_name,
       category.category_name,
       product.stock_quantity,
       product.reorder_level,
       product.reorder_level - product.stock_quantity AS units_below_reorder,
       public.fn_stock_status(product.stock_quantity, product.reorder_level) AS stock_status
FROM public.product product
JOIN public.category category
  ON category.category_id = product.category_id
WHERE product.is_active = 'Y'
  AND product.stock_quantity < product.reorder_level;