# AI Toy Store - Spring Boot App (Backend)

**Backend Developer:** Dimitri Jimenez

Spring Boot 2.7 / Java 17 / Spring Data JPA / Thymeleaf / MySQL

## How to run

1. Set up the database first using Dominick's scripts, in this order:
   `ai_toy_store_schema.sql`, then `ai_toy_store_phase2_expansion.sql` (both in the repo root),
   then `database/ai_toy_store_milestone2_updates.sql..sql` (adds the `username` column). Run each one only once.
2. In STS: File > Import > Maven > Existing Maven Projects and pick the `ai-toy-store` folder.
3. Open `src/main/resources/application.properties` and set your MySQL username and password.
   Don't commit your real password. You can also set a `DB_PASSWORD` environment variable
   in the run configuration instead.
4. Run `AiToyStoreApplication` as a Spring Boot App and go to http://localhost:8080

Hibernate is set to `ddl-auto=none`, so it uses the tables from the SQL scripts and never changes them.

## Layers (N-Layer)

| Package | What's in it |
| --- | --- |
| `com.gcu.controller` | Controllers with the @GetMapping/@PostMapping routes for each page |
| `com.gcu.business` | Services with the business logic (products, users, cart, orders) |
| `com.gcu.data` | Spring JDBC data services (`DataAccessInterface`, `UserDataService`, `ProductDataService`) and the Spring Data JPA repositories the cart and orders still use |
| `com.gcu.data.entity` | JPA entities that map to the database tables |
| `com.gcu.model` | Form objects with validation for the create/update/sign up/login pages |

## Pages

| URL | Page |
| --- | --- |
| `/` or `/home` | Home (new arrivals, featured products) |
| `/shop` | All products, sort by name or price |
| `/shop/ai-toy-models`, `/shop/accessories`, `/shop/add-ons`, `/shop/merch` | Category pages |
| `/shop/item/{id}` | View item, add to cart |
| `/cart` | Cart with subtotal, tax, shipping and place order |
| `/sign-up`, `/login`, `/logout` | Accounts (passwords hashed with BCrypt) |
| `/account` | Account details and purchase history |
| `/about-us`, `/help-faqs`, `/contact-us` | Info pages |
| `/products` | Manage products (list) |
| `/products/create` | Create a product |
| `/products/{id}` | Product details |
| `/products/update/{id}` | Update a product |
| `/products/delete/{id}` | Delete a product |

The templates in `src/main/resources/templates` are basic Bootstrap placeholders so the app runs.
Brittney's HTML can replace them, just keep the `th:` attributes so the data still shows up.
Page layouts use the Thymeleaf Layout Dialect. The main layout is `templates/layouts/defaultTemplate.html`
(head, Bootstrap, nav, footer). Each page starts with `layout:decorate="~{layouts/defaultTemplate}"` and puts its
content in `<main layout:fragment="content">`. The nav is in `templates/fragments/header.html` and the footer is in
`templates/fragments/footer.html`.

## Milestone 2: login and registration without a database

- `UserServiceInterface` is what `AccountController` uses. There are two versions of it:
  - `InMemoryUserService` (on now): users are kept in a map in memory, so they disappear when the app restarts.
  - `UserService`: saves users to the MySQL `users` table.
- Switch between them in `application.properties` with `app.users.in-memory=true` or `false`.
- Sign up asks for first name, last name, email, phone number, username and password (all required).
- Login takes the username or the email, plus the password.
- Test account for the in-memory version: `testuser` (or `test@aitoystore.com`) / `password123`.
- The cart needs a real user row, so while users are in memory the cart sends you to your account page
  with a message instead. It works again with `app.users.in-memory=false` (after running Dominick's username script).

## Milestone 3: Spring Beans, IoC and products without a database

- `config/SpringConfig.java` is a `@Configuration` class. It creates the two services as Spring beans
  with `@Bean(name = ..., initMethod = "init", destroyMethod = "destroy")`:
  - `userService` (registration and login): `InMemoryUserService` now, `UserService` (MySQL) later.
  - `productService` (product creation module): `InMemoryProductService` now, `ProductService` (MySQL) later.
- The service classes don't have `@Service` anymore and nothing calls `new` on them. Spring creates them
  (Inversion of Control) and injects them into the controllers through their constructors (Dependency Injection).
- The controllers only use the interfaces (`UserServiceInterface`, `ProductServiceInterface`), so switching
  to MySQL in Milestone 4 is just `app.users.in-memory=false` and `app.products.in-memory=false`.
- When the app starts you'll see `InMemoryProductService.init()` and `InMemoryUserService.init()` in the console,
  and the `destroy()` messages when it stops. That shows Spring managing the bean lifecycle.
- `InMemoryProductService` starts with the same 4 categories and 5 products as Dominick's SQL script.
  Products you create, edit or delete at `/products` are kept in memory, so they reset when the app restarts.
- The app now starts even if MySQL isn't running. The cart still needs the database, so until Milestone 4
  it sends you to your account page with a message.
- `Milestone3Tests` checks that Spring injects the right beans and that create product, sign up and login work
  with no database.

## Milestone 4: login, registration and products in MySQL with Spring JDBC

- New DAO layer in `com.gcu.data`:
  - `DataAccessInterface<T>`: the CRUD methods every data service has (`findAll`, `findById`, `create`, `update`, `delete`).
  - `UserDataService`: SQL for the `users` table (sign up, find by username or email, check if taken).
  - `ProductDataService`: SQL for `products`, `categories` and `inventory` (create, read, update, delete, shop queries).
  - Both are `@Repository` beans that use the `JdbcTemplate` Spring Boot builds from `spring.datasource.*`.
- `UserService` and `ProductService` now call these data services instead of JPA repositories, and
  `SpringConfig` creates them by default (`app.users.in-memory=false`, `app.products.in-memory=false`).
  Controllers didn't change at all, because they only use `UserServiceInterface` and `ProductServiceInterface`.
- Creating a product inserts into `products` and `inventory` in one transaction (`@Transactional`), so you never
  get a product without an inventory row. Delete removes the inventory row first because of the foreign key, and
  if the product is already in a cart or order it's hidden (`active = false`) instead.
- Passwords are still saved as BCrypt hashes. All SQL uses `?` parameters, so user input can't inject SQL.
- The cart and orders still use the JPA repositories on the same database, and they work with users and products
  saved by the JDBC services (sign up, create a product, add it to the cart and check out all work).
- To see the SQL in the console, uncomment `logging.level.org.springframework.jdbc.core.JdbcTemplate=DEBUG`.
- To run without MySQL like Milestone 3, set both properties back to `true`.
- `Milestone4Tests` signs up, logs in, creates, updates and deletes a product through the controllers and checks
  the rows in the database (H2 in MySQL mode, so the tests don't need MySQL running).
- Also fixed: the Milestone 3 merge left `<<<<<<<` conflict markers in `login.html`, `sign-up.html`, `account.html`,
  `product-create.html` and `style.css`, which crashed those pages.

## Notes / still to do

- Entities are done for the 8 core tables. The other 14 (addresses, promo codes, loyalty, polls, etc.) are next.
- Login just saves the user in the session for now. We can switch to Spring Security when we get to it in class, and lock `/products` to admins.
- Cart only works when logged in because `shopping_carts.user_id` is required. Guest cart can come later.
- Tax (8%) and shipping ($5.99) are hard coded in `OrderService` for now.
- If a product is already in a cart or an order, delete hides it from the shop (active = false) instead of deleting it, because of the foreign keys.
