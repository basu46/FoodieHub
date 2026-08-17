CREATE DATABASE IF NOT EXISTS food_delivery_db;
USE food_delivery_db;

-- 1. Create Core Master Tables
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS restaurants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    image_url VARCHAR(255) NOT NULL,
    rating DOUBLE DEFAULT 0,
    total_reviews INT DEFAULT 0,
    cuisine VARCHAR(255),
    opening_time VARCHAR(20),
    closing_time VARCHAR(20),
    estimated_delivery_time VARCHAR(20),
    distance DOUBLE DEFAULT 0.0,
    description TEXT,
    is_open BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS coupons (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    discount_percentage DOUBLE NOT NULL,
    max_discount_amount DOUBLE NOT NULL,
    min_order_amount DOUBLE,
    is_active BOOLEAN DEFAULT TRUE
);

-- 2. Create Dependent Tables
CREATE TABLE IF NOT EXISTS food_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT,
    restaurant_id BIGINT,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NOT NULL,
    price DOUBLE NOT NULL,
    discount_price DOUBLE,
    is_veg BOOLEAN DEFAULT TRUE,
    is_bestseller BOOLEAN DEFAULT FALSE,
    rating DOUBLE DEFAULT 0,
    availability BOOLEAN DEFAULT TRUE,
    image_url VARCHAR(255) NOT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id)
);

CREATE TABLE IF NOT EXISTS addresses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    street VARCHAR(255) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    zip_code VARCHAR(20) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

-- 3. Core Operational Tables
CREATE TABLE IF NOT EXISTS cart (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    food_item_id BIGINT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (food_item_id) REFERENCES food_items(id)
);

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    restaurant_id BIGINT,
    address_id BIGINT,
    coupon_id BIGINT,
    order_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total_amount DOUBLE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'Pending',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (restaurant_id) REFERENCES restaurants(id),
    FOREIGN KEY (address_id) REFERENCES addresses(id),
    FOREIGN KEY (coupon_id) REFERENCES coupons(id)
);

CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    food_item_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DOUBLE NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (food_item_id) REFERENCES food_items(id)
);

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL UNIQUE,
    payment_method VARCHAR(50) NOT NULL,
    payment_status VARCHAR(50) NOT NULL DEFAULT 'Pending',
    payment_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    food_item_id BIGINT NOT NULL,
    rating INT NOT NULL CHECK(rating >= 1 AND rating <= 5),
    comment TEXT,
    review_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (food_item_id) REFERENCES food_items(id)
);

CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    food_item_id BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (food_item_id) REFERENCES food_items(id),
    UNIQUE(user_id, food_item_id)
);

-- Reset auto increments (for repeated run issues in H2)
DELETE FROM admin;
DELETE FROM food_items;
DELETE FROM categories;
DELETE FROM restaurants;
DELETE FROM coupons;

-- 4. INSERT SAMPLE DATA
-- Admin
INSERT INTO admin (username, password) VALUES ('admin', '$2a$10$wY.d0J5P.w2nO/6jK3CgeOn5b5vT.Jv.3Kj.cByRjB9bT33N..4G.'); -- admin123

-- 22 Categories
INSERT INTO categories (id, name, description) VALUES 
(1, 'Pizza', 'Authentic Italian pizza with perfectly crisp crust'),
(2, 'Burger', 'Juicy burgers stacked with fresh ingredients'),
(3, 'Biryani', 'Aromatic rice layers spiced to perfection'),
(4, 'South Indian', 'Traditional dosa, idli, and South Indian curries'),
(5, 'North Indian', 'Rich curries like butter chicken, naan, and dal'),
(6, 'Chinese', 'Noodles, manchurian, and classic oriental wok tosses'),
(7, 'Italian', 'Handcrafted pastas, lasagna and more'),
(8, 'Pastas', 'Creamy, tangy, and cheesy pasta bowls'),
(9, 'Fast Food', 'Fries, sandwiches, and quick bites'),
(10, 'Healthy Food', 'Salads, quinoa bowls, protein packed meals'),
(11, 'Chicken Specials', 'Fried, grilled and special chicken delicacies'),
(12, 'Sea Food', 'Catch of the day - Prawns, Fish and Crab'),
(13, 'Rolls', 'Kathi rolls, shawarmas, loaded veggie wraps'),
(14, 'Breakfast', 'Morning start specials - Poha, eggs, upma'),
(15, 'Desserts', 'Decadent cakes and sweet treats'),
(16, 'Ice Cream', 'Frozen delights, sundaes and classic scoops'),
(17, 'Juices', 'Freshly squeezed fruit and veg juices'),
(18, 'Milkshakes', 'Thick, creamy shakes in various flavors'),
(19, 'Coffee', 'Espresso to latte, get caffeinated'),
(20, 'Tea', 'Chai, green tea, iced tea'),
(21, 'Snacks', 'Samosa, nachos, hot quick evening fixes'),
(22, 'Wraps', 'Healthy and hearty tortilla wraps');

-- Restaurants
INSERT INTO restaurants (id, name, image_url, rating, total_reviews, cuisine, opening_time, closing_time, estimated_delivery_time, distance, description, is_open) VALUES
(1, 'Dominos Pizza', 'https://images.unsplash.com/photo-1513104890138-7c749659a591?w=800', 4.5, 1205, 'Pizza, Fast Food', '10:00 AM', '11:00 PM', '25 mins', 1.2, 'Classic pan pizzas and garlic bread.', true),
(2, 'Burger King', 'https://images.unsplash.com/photo-1571091718767-18b5b1457add?w=800', 4.3, 850, 'Burger, Fast Food', '09:00 AM', '12:00 AM', '30 mins', 2.0, 'Home of the Whopper.', true),
(3, 'Behrouz Biryani', 'https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=800', 4.7, 3400, 'Biryani, North Indian', '11:30 AM', '11:30 PM', '40 mins', 3.5, 'The royal biryani experience.', true),
(4, 'Truffles', 'https://images.unsplash.com/photo-1550547660-d9450f859349?w=800', 4.8, 5200, 'Cafe, Italian, Burger', '10:00 AM', '10:30 PM', '45 mins', 4.1, 'Bengaluru''s favorite cafe.', true),
(5, 'A2B - Adyar Ananda Bhavan', 'https://images.unsplash.com/photo-1589301760014-d929f39ce9b0?w=800', 4.4, 2100, 'South Indian, Snacks', '07:00 AM', '10:00 PM', '20 mins', 0.8, 'Authentic South Indian vegetarian food.', true),
(6, 'Empire Restaurant', 'https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=800', 4.1, 4500, 'North Indian, Chinese', '11:00 AM', '02:00 AM', '35 mins', 1.5, 'Late night cravings fixed.', true),
(7, 'Mainland China', 'https://images.unsplash.com/photo-1541592106381-b31e9677c0e5?w=800', 4.6, 950, 'Chinese, Asian', '12:00 PM', '11:00 PM', '50 mins', 5.0, 'Premium Chinese dining.', true),
(8, 'The Dessert Studio', 'https://images.unsplash.com/photo-1551024601-bec78aea704b?w=800', 4.9, 120, 'Desserts, Ice Cream', '12:00 PM', '01:00 AM', '15 mins', 0.5, 'Sweeten your day.', true);

-- Coupons
INSERT INTO coupons (code, discount_percentage, max_discount_amount, min_order_amount, is_active) VALUES
('WELCOME50', 50.0, 100.0, 149.0, true),
('FESTIVE20', 20.0, 150.0, 299.0, true),
('FLAT100', 0, 100.0, 499.0, true);

-- Food Items (Diverse seed data for presentation covering the categories)
INSERT INTO food_items (category_id, restaurant_id, name, description, price, discount_price, is_veg, is_bestseller, rating, image_url) VALUES
(1, 1, 'Margherita Pizza', 'Classic cheese and tomato pizza.', 249.0, 199.0, true, true, 4.5, 'https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=600'),
(1, 1, 'Pepperoni Pizza', 'Loaded with chicken pepperoni and extra cheese.', 399.0, 349.0, false, true, 4.8, 'https://images.unsplash.com/photo-1628840042765-356cda07504e?w=600'),
(1, 1, 'Farmhouse Pizza', 'Onion, capsicum, tomato and grilled mushroom.', 299.0, 259.0, true, false, 4.2, 'https://images.unsplash.com/photo-1571407970349-bc81e7e96d47?w=600'),
(1, 4, 'Cheese Burst Pizza', 'Extra cheesy pizza with a liquid cheese center.', 449.0, 399.0, true, true, 4.9, 'https://images.unsplash.com/photo-1513104890138-7c749659a591?w=600'),

(2, 2, 'Classic Veg Burger', 'Potato patty with fresh veggies and eggless mayo.', 129.0, 99.0, true, true, 4.3, 'https://images.unsplash.com/photo-1550547660-d9450f859349?w=600'),
(2, 2, 'Crispy Chicken Burger', 'Fried chicken patty with iceberg lettuce and sauces.', 199.0, 169.0, false, true, 4.6, 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600'),
(2, 4, 'Truffles Special Burger', 'Double patty gourmet burger with melted cheese.', 249.0, 229.0, false, true, 4.8, 'https://images.unsplash.com/photo-1554508498-508b172d7335?w=600'),
(2, 4, 'Paneer King Burger', 'Spicy paneer patty packed with flavors.', 179.0, null, true, false, 4.1, 'https://images.unsplash.com/photo-1594212848116-e8d120a1eb97?w=600'),

(3, 3, 'Hyderabadi Chicken Biryani', 'Authentic dum biryani cooked to perfection.', 349.0, 299.0, false, true, 4.9, 'https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=600'),
(3, 3, 'Subz-e-Biryani', 'Vegetable dum biryani with fragrant spices.', 249.0, 209.0, true, false, 4.4, 'https://images.unsplash.com/photo-1631515243349-e0cb75fb8d3a?w=600'),
(3, 6, 'Mutton Dum Biryani', 'Tender mutton pieces in rich basmati rice.', 450.0, 399.0, false, true, 4.7, 'https://images.unsplash.com/photo-1589302168068-964664d93cb0?w=600'),

(4, 5, 'Masala Dosa', 'Crispy crepe served with chutney and sambar.', 110.0, 95.0, true, true, 4.6, 'https://images.unsplash.com/photo-1589301760014-d929f39ce9b0?w=600'),
(4, 5, 'Idli Vada Combo', '2 Soft idlis and 1 crispy vada.', 85.0, null, true, true, 4.5, 'https://images.unsplash.com/photo-1589301760014-d929f39ce9b0?w=600'),

(5, 6, 'Butter Chicken', 'Tender chicken in creamy tomato gravy.', 320.0, 280.0, false, true, 4.8, 'https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=600'),
(5, 6, 'Paneer Tikka Masala', 'Charcoal grilled paneer in spicy gravy.', 290.0, null, true, true, 4.5, 'https://images.unsplash.com/photo-1551881192-002d02bb87b7?w=600'),
(5, 6, 'Garlic Naan', 'Tandoori bread flavored with garlic.', 60.0, null, true, false, 4.7, 'https://images.unsplash.com/photo-1606850244795-888eeafefcb5?w=600'),

(6, 7, 'Veg Hakka Noodles', 'Wok tossed noodles with crunchy veggies.', 220.0, null, true, true, 4.5, 'https://images.unsplash.com/photo-1585032226651-759b368d7246?w=600'),
(6, 7, 'Chilli Chicken', 'Spicy fried chicken tossed with capsicum.', 280.0, 240.0, false, true, 4.7, 'https://images.unsplash.com/photo-1525755662778-989d0524087e?w=600'),

(15, 8, 'Chocolate Lava Cake', 'Gooey molten chocolate dessert.', 180.0, 150.0, true, true, 4.9, 'https://images.unsplash.com/photo-1551024601-bec78aea704b?w=600'),
(15, 8, 'Red Velvet Slice', 'Classic red velvet cake with cream cheese frosting.', 220.0, null, true, false, 4.6, 'https://images.unsplash.com/photo-1616541823729-00fe0aacd32c?w=600'),

(16, 8, 'Belgian Chocolate Ice Cream', 'Rich Belgian chocolate scoop.', 140.0, null, true, true, 4.8, 'https://images.unsplash.com/photo-1563805042-7684c8a9e9cb?w=600'),

(9, 2, 'French Fries', 'Crispy, salty, golden fries.', 99.0, null, true, true, 4.5, 'https://images.unsplash.com/photo-1576107232684-1279f390859f?w=600');

-- The script covers essential examples per request category.
