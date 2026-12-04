# Milestone 7 Database Test Plan and Results

Execution Date: December 4, 2026
Author: Dominick J. Spegnolo
Environment: Local MySQL 8.0.46

## Product REST API Database Verification

| ID | Test | Observed Result | Status |
|---|---|---|---|
| DB7-01 | Database connectivity | MySQL 8.0.46 connected | PASS |
| DB7-02 | Schema verification | 22 tables | PASS |
| DB7-03 | Retrieve all products | Five records returned | PASS |
| DB7-04 | Product availability | Five products available | PASS |
| DB7-05 | Retrieve desired product | Toy Charger, ID 1 | PASS |
| DB7-06 | Single-record retrieval | One matching product | PASS |
| DB7-07 | Nonexistent product | ID 6 returned zero records | PASS |
| DB7-08 | Price integrity | Zero invalid prices | PASS |
| DB7-09 | SKU uniqueness | Zero duplicate groups | PASS |
| DB7-10 | Category relationships | Zero orphaned products | PASS |
| DB7-11 | Product indexes | Three indexes verified | PASS |
| DB7-12 | Query efficiency | PRIMARY index, const access | PASS |

## Milestone 6 Regression Tests

| ID | Test | Observed Result | Status |
|---|---|---|---|
| DB-01 | Spring Boot startup | Integrated application required | PENDING TEAM |
| DB-02 | Retrieve products | Five original records | PASS - SQL |
| DB-03 | Update product price | Temporary price changed to 24.99 | PASS - SQL |
| DB-04 | Create product | Temporary product ID 10 | PASS - SQL |
| DB-05 | Delete product | Zero remaining temporary products | PASS - SQL |
| DB-06 | Verify schema | 22 tables | PASS |
| DB-07 | Verify foreign keys | 23 column references | PASS |
| DB-08 | Verify inventory | 50 total units | PASS |

## Security Regression Tests

| ID | Test | Observed Result | Status |
|---|---|---|---|
| SEC-01 | Authentication schema | Required columns present | PASS |
| SEC-02 | User primary key | Verified | PASS |
| SEC-03 | Email uniqueness | Unique index verified | PASS |
| SEC-04 | Duplicate email audit | Zero duplicate groups | PASS - Empty baseline |
| SEC-05 | Duplicate username audit | Zero duplicate groups | PASS - Empty baseline |
| SEC-06 | Incomplete account audit | Zero incomplete accounts | PASS - Empty baseline |
| SEC-07 | User relationships | Six foreign-key references | PASS |
| SEC-08 | Temporary account creation | User ID 5 created | PASS |
| SEC-09 | Email lookup | One matching account | PASS |
| SEC-10 | Account rollback | Zero remaining test accounts | PASS |
| SEC-11 | Password hash format | 60-character synthetic BCrypt value | PASS - SQL |
| SEC-12 | Default role | CUSTOMER | PASS |
| SEC-13 | Valid application login | Integrated testing required | PENDING TEAM |
| SEC-14 | Invalid application login | Integrated testing required | PENDING TEAM |
| SEC-15 | Unauthenticated page access | Integrated testing required | PENDING TEAM |
| SEC-16 | Registration accessibility | Integrated testing required | PENDING TEAM |
| SEC-17 | Logout and session termination | Integrated testing required | PENDING TEAM |

## REST API Integration Tests

These tests must be executed against the integrated application.

| ID | Test | Expected Result | Status |
|---|---|---|---|
| API-01 | Authenticated all-product request | HTTP 200 | PENDING TEAM |
| API-02 | Authenticated individual product request | HTTP 200 | PENDING TEAM |
| API-03 | Nonexistent product request | HTTP 404 recommended | PENDING TEAM |
| API-04 | Missing authentication | HTTP 401 | PENDING TEAM |
| API-05 | Invalid credentials | HTTP 401 | PENDING TEAM |
| API-06 | Database and API response consistency | Matching product data | PENDING TEAM |

## Testing Summary

All 31 database-level test entries passed.
Six inherited application-level test entries remain pending.
Six additional REST API integration tests remain pending.

The database tests verify storage, retrieval, integrity, and
transactional behavior. They do not establish HTTP response
behavior or actual Spring Security password authentication.

## Evidence Files

- product_verification_results.txt
- security_verification_results.txt
- authentication_storage_results.txt
- product_crud_regression_results.txt

All original product prices and inventory quantities were
preserved. The CRUD regression command returned exit code 0.
