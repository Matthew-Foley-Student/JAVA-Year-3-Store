# Database Installation and Configuration

## Requirements

- MySQL Server 8.0
- Java Development Kit 17
- Maven
- Spring Boot application source
- MySQL Workbench (optional)

## Database Installation

1. Start the MySQL service.
2. Create a dedicated empty database named ai_toy_store.
3. Review the final schema SQL file.
4. Import the final schema into the empty database.
5. Load approved seed data separately.
6. Confirm the expected tables and relationships.

WARNING: The schema export contains DROP TABLE statements.
Do not import it into an existing populated database
without reviewing the script and creating a backup.

The final schema export contains structure only and
does not include application seed records.

## Application Configuration

Configure the following environment variables:

SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/ai_toy_store?serverTimezone=UTC

SPRING_DATASOURCE_USERNAME=<database-user>

SPRING_DATASOURCE_PASSWORD=<database-password>

APP_PRODUCTS_IN_MEMORY=false

APP_USERS_IN_MEMORY=false

SPRING_JPA_HIBERNATE_DDL_AUTO=none

SPRING_SQL_INIT_MODE=never

SERVER_PORT=8080

## Application Startup

From the Spring Boot application directory:

mvn clean compile
mvn spring-boot:run

Open http://localhost:8080

## Verification

Confirm that the application starts, products load from
MySQL, and authorized database operations succeed.

Run the included verification scripts against an
appropriate local test database after reviewing them.

## Credential Management

Never commit database passwords or production credentials
to GitHub. Use environment variables or an approved
secret-management mechanism.
