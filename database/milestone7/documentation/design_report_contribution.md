# Milestone 7 Database Design Report Contribution

Author: Dominick J. Spegnolo
Date: December 4, 2026

## General Technical Approach

The database layer continues to use MySQL 8.0.46 and the
existing relational architecture developed during previous
milestones. Milestone 7 emphasizes compatibility with RESTful
product retrieval and database-backed authentication.

The existing schema was evaluated before implementation.
No structural database modifications were necessary.

## Key Technical Decisions

1. Preserve the existing 22-table database architecture.
2. Use the product primary key for individual retrieval.
3. Retain unique SKU and email indexes.
4. Use explicit column selection in verification queries.
5. Reuse established regression and security test scripts.
6. Isolate temporary test records within transactions.
7. Separate database verification from HTTP integration testing.

## Database Service API Support

### Retrieve All Products

Data source: products table.

Operation: SELECT product records ordered by product_id.

Observed result: Five original product records.

### Retrieve Desired Product

Data source: products table.

Operation: SELECT product record using product_id.

Observed result: Exactly one record for product ID 1.

A nonexistent identifier returned zero matching records.

### Authentication Data Support

Data source: users table.

Relevant columns include user_id, email, password_hash,
and role.

The unique email index supports deterministic account lookup.
The password_hash column provides sufficient storage capacity
for BCrypt-formatted password values.

## Installation and Configuration

MySQL Server 8.0.46
Database name: ai_toy_store
Local development environment: Windows

Existing DDL scripts remain available under milestone4/schema.
Existing ER diagram and database documentation remain under
the previous milestone directories.

Do not rerun destructive schema dump scripts against a
populated database without an approved backup and restore plan.

## Entity Relationship Diagram and DDL

The existing Milestone 4 ER diagram remains applicable because
no schema modifications were required for Milestone 7.

The 22 existing table definition files remain the authoritative
database structure for this contribution.

## Performance and Efficiency

MySQL EXPLAIN demonstrated indexed primary-key retrieval
with const access and one estimated row examined.

No additional product retrieval indexes were necessary for
the tested primary-key lookup.

## Known Issues and Risks

- The local users table has no persistent registered accounts.
- Actual application password validation remains unverified.
- Username uniqueness is not enforced by the current schema.
- HTTP Basic authentication requires HTTPS outside local testing.
- Integrated REST endpoint behavior requires team verification.
- Transactional tests may advance auto-increment counters.

## Planning and Completed Tasks

| Task | Status |
|---|---|
| Database architecture review | Complete |
| Product retrieval verification | Complete |
| Query performance verification | Complete |
| Authentication storage verification | Complete |
| Database regression testing | Complete |
| Execution evidence generation | Complete |
| Independent peer review | Pending team review |
| Integrated application testing | Pending team execution |

## Conclusion

The database layer successfully demonstrated the SQL-level
capabilities necessary to support the Milestone 7 REST API
requirements. Existing relational integrity, authentication
storage, product retrieval, and regression behavior were
preserved without introducing unnecessary schema changes.
