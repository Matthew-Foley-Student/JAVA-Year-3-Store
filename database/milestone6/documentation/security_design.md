# Database Security Design

## General Technical Approach

The existing MySQL relational database provides the
persistence layer for the enterprise N-Layer application.

Spring Security is intended to authenticate users through
the application's business and data access layers using
stored account information.

## Authentication Data Model

Table: users

| Column | Purpose |
|---|---|
| user_id | Unique account identifier |
| email | Unique email-based authentication identifier |
| password_hash | Encoded password storage |
| first_name | User identification |
| last_name | User identification |
| role | Authorization role |
| username | Optional username |
| created_at | Account creation timestamp |
| updated_at | Account modification timestamp |

## Key Technical Decisions

1. Preserve the existing 22-table database architecture.
2. Recommend email as the authentication identifier.
3. Use application-generated BCrypt password hashes.
4. Preserve CUSTOMER as the default database role.
5. Maintain existing foreign-key relationships.
6. Use parameterized queries for account retrieval.
7. Avoid storing plaintext passwords.
8. Use isolated transactions for database testing.

## Proposed Spring Security Integration

The application should retrieve the user record through
a repository or DAO and map it to Spring Security
UserDetails.

Password verification should be performed by a compatible
PasswordEncoder rather than by SQL string comparison.

The application must map database roles consistently
to Spring Security granted authorities.

Login and registration must remain publicly accessible.
All other application pages must require authentication.

## Referential Integrity

The users table is referenced by:

- customer_addresses
- loyalty_accounts
- orders
- poll_votes
- shopping_carts
- support_messages

These relationships were preserved during testing.

## ER Diagram and DDL

The existing Milestone 4 ER diagram and DDL scripts
remain the authoritative database design artifacts,
subject to final team integration review.

No new database tables were introduced for this milestone.

## Implementation Status

The database schema supports the proposed integration.
The actual Spring Security configuration and password
encoder behavior must be verified by the application team.
