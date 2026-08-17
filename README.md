# Food Delivery Web Application

A beginner-friendly food delivery web app built with Java Spring Boot, MySQL, Thymeleaf, Bootstrap, HTML, CSS, and JavaScript.

## Features
- Welcome page with Register and Login
- User registration with validation and BCrypt password hashing
- Secure login with session management
- Food menu with images, descriptions, and prices
- Add items to cart and update quantities
- Place orders and view order history

## Tech Stack
- Java 17
- Spring Boot 3.x
- Spring Data JPA
- Thymeleaf
- MySQL
- Bootstrap 5

## Setup Instructions
1. Install Java 17 and Maven.
2. The app now runs by default with an embedded H2 database, so it starts immediately without MySQL.
3. If you want MySQL instead, set these environment variables before running:

```bash
set DB_URL=jdbc:mysql://localhost:3306/food_delivery_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
set DB_USERNAME=root
set DB_PASSWORD=your_mysql_password
set DB_DRIVER=com.mysql.cj.jdbc.Driver
```

4. Run the SQL script in `food_delivery.sql` if you want to use MySQL.
5. Run:

```bash
mvn spring-boot:run
```

6. Open: http://localhost:8080
