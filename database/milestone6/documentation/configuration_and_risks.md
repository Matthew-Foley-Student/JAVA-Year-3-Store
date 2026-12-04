# Database Installation and Configuration

## Prerequisites

- MySQL Server 8.0
- MySQL Workbench
- Project-compatible Java Development Kit
- Maven
- Git

## Configuration Instructions

1. Clone the team GitHub repository.
2. Review the Milestone 4 database DDL scripts.
3. Configure a local ai_toy_store database.
4. Apply required DDL in dependency order if the database
   has not already been initialized.
5. Configure the Spring Boot datasource using local
   credentials or environment variables.
6. Verify database connectivity.
7. Execute the Milestone 6 verification scripts.
8. Start the integrated Spring Boot application.
9. Execute the application security test cases.

## Datasource Example

spring.datasource.url=jdbc:mysql://localhost:3306/ai_toy_store
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

## Safety Considerations

Existing MySQL dump files contain DROP TABLE statements.
Do not execute these against a populated database without
a verified backup and explicit authorization.

Do not commit database credentials or plaintext passwords.

## Known Issues and Risks

| Risk | Mitigation |
|---|---|
| Password encoder incompatibility | Verify BCrypt format and actual password matching |
| Empty users table | Register a controlled test account |
| Role mapping mismatch | Verify Spring Security authority mapping |
| Optional nonunique usernames | Use unique email for authentication or review username constraints |
| Database credential exposure | Use environment variables |
| Destructive DDL execution | Back up data and use isolated development databases |
| Unverified application security | Execute integrated security tests |
| JDBC versus JPA implementation | Confirm course requirements and team implementation |
| Branch integration conflicts | Perform peer review before merging |

## Database Preservation

The regression tests preserved the existing product
records, inventory quantities, and database relationships.

Transaction rollback may still consume auto-increment
identifiers. Identifier gaps are expected and do not
indicate missing production records.

## Troubleshooting and Resolution

During final verification, MySQL Workbench initially
reported SQL syntax error 1064.

The SQL scripts were rewritten using UTF-8 encoding
without a byte order mark. An additional file-lock
issue was resolved by closing MySQL Workbench before
rewriting the authentication script.

Subsequent authentication testing completed successfully.
The consolidated verification script reached its final
cleanup query without errors in the visible final statements.

No database schema changes were required.

## Troubleshooting and Resolution

During final verification, MySQL Workbench initially
reported SQL syntax error 1064.

The SQL scripts were rewritten using UTF-8 encoding
without a byte order mark. An additional file-lock
issue was resolved by closing MySQL Workbench before
rewriting the authentication script.

Subsequent authentication testing completed successfully.
The consolidated verification script reached its final
cleanup query without errors in the visible final statements.

No database schema changes were required.
