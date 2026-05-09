INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 1, 'Lasagna', 'Classic baked pasta with rich tomato sauce.', 10.5, 'resources/lasagna.jpg', 700, 'Main', 10, true, 25, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 1);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 2, 'Carbonara', 'Creamy pasta tossed with pancetta and parmesan.', 10.5, 'resources/carbonara.jpg', 800, 'Main', 10, true, 20, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 2);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 3, 'Eggplant Caponata', 'Sweet and sour Sicilian aubergine dish.', 10.5, 'resources/eggplant.jpg', 650, 'Main', 10, true, 20, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 3);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 4, 'Mushroom Risotto', 'Creamy arborio rice with mushrooms.', 10.5, 'resources/risotto.jpg', 500, 'Main', 10, true, 30, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 4);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 5, 'Margherita Pizza', 'Classic neapolitan pizza with tomatoes, house-made mozzarella, fresh basil leaves, and extra virgin olive oil.', 10.5, 'resources/margherita.jpg', 900, 'Main', 10, true, 30, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 5);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 6, 'Caprese Salad', 'Italian salad with our house-made mozzarella, tomatoes, fresh basil, and olive oil.', 10.5, 'resources/capresesalad.jpg', 300, 'Side', 10, true, 10, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 6);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 7, 'Polenta', 'Creamy cornmeal served as a gluten-free side.', 10.5, 'resources/polenta.jpg', 300, 'Side', 10, true, 15, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 7);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 8, 'Foccacia', 'Fresh italian flatbread made back of house.', 10.5, 'resources/focaccia.jpg', 350, 'Side', 10, true, 5, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 8);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 9, 'Arancini', 'Deep fried italian rice balls stuffed with mozzarella.', 10.5, 'resources/arancini.jpg', 700, 'Side', 10, true, 10, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 9);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 10, 'Tiramisu', 'Authentic italian tiramisu composed of creamy mascarpone filling and espresso-soaked ladyfingers, topped with cocoa powder.', 10.5, 'resources/tiramisu.jpg', 600, 'Dessert', 10, true, 5, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 10);

INSERT INTO menu_item(id, name, description, price, image, calories, category, units, is_available, preparing_time, cost_price)
SELECT 11, 'Panna Cotta', 'Vanilla cream topped with a medley of berries', 8.0, 'resources/pannacotta.jpg', 400, 'Dessert', 10, true, 5, 0
WHERE NOT EXISTS (SELECT 1 FROM menu_item WHERE id = 11);


INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 3, 'Dairy Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 3 AND tag = 'Dairy Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 3, 'Gluten Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 3 AND tag = 'Gluten Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 3, 'Vegan'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 3 AND tag = 'Vegan');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 3, 'Vegetarian'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 3 AND tag = 'Vegetarian');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 4, 'Vegetarian'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 4 AND tag = 'Vegetarian');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 4, 'Egg Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 4 AND tag = 'Egg Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 5, 'Vegetarian'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 5 AND tag = 'Vegetarian');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 5, 'Egg Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 5 AND tag = 'Egg Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 6, 'Gluten Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 6 AND tag = 'Gluten Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 6, 'Vegetarian'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 6 AND tag = 'Vegetarian');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 6, 'Egg Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 6 AND tag = 'Egg Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 7, 'Gluten Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 7 AND tag = 'Gluten Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 7, 'Dairy Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 7 AND tag = 'Dairy Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 7, 'Egg Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 7 AND tag = 'Egg Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 7, 'Vegan'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 7 AND tag = 'Vegan');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 7, 'Vegetarian'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 7 AND tag = 'Vegetarian');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 8, 'Dairy Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 8 AND tag = 'Dairy Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 8, 'Egg Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 8 AND tag = 'Egg Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 8, 'Vegan'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 8 AND tag = 'Vegan');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 8, 'Vegetarian'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 8 AND tag = 'Vegetarian');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 10, 'Vegetarian'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 10 AND tag = 'Vegetarian');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 11, 'Gluten Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 11 AND tag = 'Gluten Free');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 11, 'Vegetarian'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 11 AND tag = 'Vegetarian');

INSERT INTO menu_item_tags (menu_item_id, tag)
SELECT 11, 'Egg Free'
WHERE NOT EXISTS (SELECT 1 FROM menu_item_tags WHERE menu_item_id = 11 AND tag = 'Egg Free');

ALTER TABLE menu_item ALTER COLUMN id RESTART WITH (SELECT COALESCE(MAX(id), 11) + 1 FROM menu_item);
INSERT INTO vat_rate (category, rate, description, created_at, updated_at)
VALUES
('standard', 0.20, 'The standard VAT rate in the UK',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('zero_rate', 0.00,
 'Broadly not applicable to catering services. Cold takeout may be valid.',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);


ALTER TABLE menu_item ALTER COLUMN id RESTART WITH (SELECT COALESCE(MAX(id), 4) + 1 FROM menu_item);