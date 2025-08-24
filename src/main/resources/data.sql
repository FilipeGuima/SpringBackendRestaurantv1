-- Create Customers first, without any user link initially
INSERT INTO CUSTOMERS (first_name, last_name, email, creation_date) VALUES ('Admin', 'User', 'admin@app.com', '2025-01-01');
INSERT INTO CUSTOMERS (first_name, last_name, email, creation_date) VALUES ('John', 'Doe', 'john@gmail.com', '2025-05-23');
INSERT INTO CUSTOMERS (first_name, last_name, email, creation_date) VALUES ('Jane', 'Stewart', 'jane@gmail.com', '2025-06-14');
INSERT INTO CUSTOMERS (first_name, last_name, email, creation_date) VALUES ('Jasmine', 'Tadeu', 'jasmine@gmail.com', '2024-07-28');

-- Create Users and link them to the customers by their customer_id
-- Passwords are: admin123, user123, user123, user123
INSERT INTO USERS (username, password, role, customer_id) VALUES ('admin@app.com', '$2a$10$TTTQwvRhBFBV5ho/gie1IeEZWGpI7P3sj6/4GmfQoaeZPO/rBJPE.', 'ADMIN', 1);
INSERT INTO USERS (username, password, role, customer_id) VALUES ('john@gmail.com', '$2a$10$qamkgcKyhMn.tgXRqw42eeFAl.SVGZv0onZKm8tpiHWeZAVHyoULK', 'USER', 2);
INSERT INTO USERS (username, password, role, customer_id) VALUES ('jane@gmail.com', '$2a$10$qamkgcKyhMn.tgXRqw42eeFAl.SVGZv0onZKm8tpiHWeZAVHyoULK', 'USER', 3);
INSERT INTO USERS (username, password, role, customer_id) VALUES ('jasmine@gmail.com', '$2a$10$qamkgcKyhMn.tgXRqw42eeFAl.SVGZv0onZKm8tpiHWeZAVHyoULK', 'USER', 4);


-- Menu Items (unchanged)
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('chicken_poke_bowl', 13.50, 650, 'chicken.png', 'FOOD');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('salmon_poke_bowl', 15.00, 700, 'salmon.png', 'FOOD');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('shrimp_poke_bowl', 14.50, 620, 'shrimp.png', 'FOOD');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('tofu_poke_bowl', 12.50, 580, 'tofu.png', 'FOOD');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('tuna_poke_bowl', 15.50, 680, 'tuna.png', 'FOOD');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('sushi_combo_1', 18.00, 800, 'combo1.png', 'FOOD');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('sushi_combo_2', 22.00, 950, 'combo2.png', 'FOOD');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('caipirinha', 9.00, 250, 'caipirinha.png', 'DRINK');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('espresso_martini', 11.00, 280, 'espresso_martini.png', 'DRINK');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('paloma', 10.00, 200, 'paloma.png', 'DRINK');
INSERT INTO MENU_ITEMS (name, price, calories, image_name, item_type) VALUES ('pina_colada', 10.50, 350, 'pina.png', 'DRINK');

-- Orders (unchanged, still linked to customer_id)
INSERT INTO ORDERS (order_date, status, customer_id) VALUES (CURRENT_DATE, 'PENDING', 2);
INSERT INTO ORDERS (order_date, status, customer_id) VALUES (CURRENT_DATE - 1, 'DELIVERED', 3);
INSERT INTO ORDERS (order_date, status, customer_id) VALUES (CURRENT_DATE - 2, 'PREPARING', 2);
INSERT INTO ORDERS (order_date, status, customer_id) VALUES (CURRENT_DATE - 1, 'DELIVERED', 4);

-- Order Menu Items (unchanged)
INSERT INTO ORDER_MENU_ITEMS (order_id, menu_item_id) VALUES (1, 1);
INSERT INTO ORDER_MENU_ITEMS (order_id, menu_item_id) VALUES (1, 10);
INSERT INTO ORDER_MENU_ITEMS (order_id, menu_item_id) VALUES (2, 6);
INSERT INTO ORDER_MENU_ITEMS (order_id, menu_item_id) VALUES (2, 7);
INSERT INTO ORDER_MENU_ITEMS (order_id, menu_item_id) VALUES (3, 5);
INSERT INTO ORDER_MENU_ITEMS (order_id, menu_item_id) VALUES (3, 11);
INSERT INTO ORDER_MENU_ITEMS (order_id, menu_item_id) VALUES (4, 2);
INSERT INTO ORDER_MENU_ITEMS (order_id, menu_item_id) VALUES (4, 9);