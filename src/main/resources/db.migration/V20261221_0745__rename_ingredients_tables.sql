RENAME TABLE IF EXISTS ingredients_reference TO ingredients;

ALTER TABLE IF EXISTS ingredients
    RENAME COLUMN IF EXISTS ingredient_ref_id TO ingredient_id;

ALTER TABLE IF EXISTS recipe_ingredients
    RENAME COLUMN IF EXISTS ingredient_id TO recipe_ingredient_id,
    RENAME COLUMN IF EXISTS ingredient_ref_id TO ingredient_id;