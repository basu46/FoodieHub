CREATE DATABASE IF NOT EXISTS foodiehub;
USE foodiehub;

-- Hibernate will automatically generate tables based on the Entity classes (User, Order, FoodItem, etc)
-- because of `spring.jpa.hibernate.ddl-auto=update` in application.properties.

-- However, if you would like to manually create the Users table, you can uncomment the following:
/*
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255) NOT NULL DEFAULT 'ROLE_CUSTOMER',
    status VARCHAR(255) NOT NULL DEFAULT 'Active',
    created_at DATETIME NOT NULL
);
*/

-- IMPORTANT: By default, Spring Boot will manage your database schema via Hibernate.
-- Just ensure you have MySQL running on localhost:3306 with credentials root/root as defined in application.properties.
