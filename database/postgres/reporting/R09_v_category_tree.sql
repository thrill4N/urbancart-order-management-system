CREATE OR REPLACE VIEW public.v_category_tree AS
WITH RECURSIVE category_path AS (
    SELECT category_id,
           parent_category_id,
           category_name,
           0 AS depth,
           ARRAY[category_id] AS id_path,
           ARRAY[category_name::text] AS name_path
    FROM public.category
    WHERE parent_category_id IS NULL
    UNION ALL
    SELECT child.category_id,
           child.parent_category_id,
           child.category_name,
           parent.depth + 1,
           parent.id_path || child.category_id,
           parent.name_path || child.category_name::text
    FROM public.category child
    JOIN category_path parent
      ON child.parent_category_id = parent.category_id
    WHERE NOT child.category_id = ANY(parent.id_path)
)
SELECT category_id,
       parent_category_id,
       category_name,
       depth,
       array_to_string(name_path, ' / ') AS category_path
FROM category_path;