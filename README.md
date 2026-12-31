# Record Shop E-Commerce API

This is my capstone project for the backend E-Commerce API (Record Shop). It is a Spring Boot REST API connected to a MySQL database that handles user authentication with JWT, categories, products, and a shopping cart.

## Technology Stack

* **Java 17**

* **Spring Boot** (Web, Spring Data JPA, Security)

* **MySQL**

* **JWT** (for login and protected endpoints)

* **Maven**

* **Insomnia** (used for testing endpoints)

## Project Structure

* `controllers` – REST endpoints for Authentication, Categories, Products, and Shopping Cart

* `service` – Business logic (search filtering, stock updates, cart calculations, and other operations)

* `repository` – Spring Data JPA interfaces

* `models` – Entities and DTOs (Data Transfer Objects)

* `security` – JWT filter, token provider, and Spring Security configuration

## Setup and Running Locally

1. Make sure MySQL is running and the `recordshop` database is created.

2. Check `src/main/resources/application.properties` and update your database credentials if needed (or set environment variables):

```
spring.datasource.url=jdbc:mysql://localhost:3306/${DB_NAME:recordshop}
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:password}

```

3. Run the application from your IDE (`ECommerceApplication.java`) or with Maven:

```
mvn spring-boot:run

```

4. The API runs on `http://localhost:8080`.

5. You can also view the Swagger documentation at `http://localhost:8080/swagger-ui.html`.

## API Endpoints

### Authentication

| Method | Endpoint | Access | Description | 
| ----- | ----- | ----- | ----- | 
| `POST` | `/register` | Public | Create a new user account and profile | 
| `POST` | `/login` | Public | Log in and get a JWT | 

## Bugs Fixed and Features Added

* **Phase 1 (Categories):** Implemented the CRUD (Create, Read, Update, and Delete) methods in `CategoryService` and connected them in `CategoriesController` with administrator-only access for creating, updating, and deleting.

* **Phase 2 (Products):**

  * Fixed the search bug in `ProductService.search(...)` where non-featured products were getting filtered out, and added null checks for price and subcategory filters.

  * Fixed the update bug in `ProductService.update(...)` where `stock` was not being saved when sending an update request to `/products/{id}`.

* **Phase 3 (Shopping Cart):** Built out `ShoppingCartService` and `ShoppingCartController` with `@Transactional` on the add, update, and clear methods.

## Testing with Insomnia

1. Import the test collection into Insomnia.

2. Call `POST /login` with your test user and administrator accounts to get fresh JWTs.

3. Paste those tokens into `userToken` and `adminToken` in your Insomnia **Base Environment**.

4. Run the test suite. All 32 tests currently pass.

*(Note: Tokens expire after 30 hours based on `jwt.token-timeout-seconds=108000` in `application.properties`, so if you start getting `Token Invalid.` in the console, just log in again and update the environment variables.)*