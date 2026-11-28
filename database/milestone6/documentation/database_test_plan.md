# Milestone 6 Database Test Plan

Execution Date: November 28, 2026

## Milestone 5 Regression Tests

| ID | Test | Observed Result | Status |
|---|---|---|---|
| DB-01 | Spring Boot startup | Requires integrated application execution | Pending |
| DB-02 | Retrieve products | Five database records returned | PASS - SQL |
| DB-03 | Update product price | Temporary price changed from 19.99 to 24.99 | PASS - SQL |
| DB-04 | Create product | Temporary product ID 9 created | PASS - SQL |
| DB-05 | Delete product | Zero matching temporary products | PASS - SQL |
| DB-06 | Verify schema | 22 tables returned | PASS |
| DB-07 | Verify foreign keys | 23 column references returned | PASS |
| DB-08 | Verify inventory | Five products with ten units each | PASS |

## Security Verification Tests

| ID | Test | Observed Result | Status |
|---|---|---|---|
| SEC-01 | Authentication schema | Required email and password hash columns present | PASS |
| SEC-02 | Primary key | user_id primary key verified | PASS |
| SEC-03 | Email uniqueness | Unique email index verified | PASS |
| SEC-04 | Duplicate email audit | Zero duplicate groups | PASS - empty baseline |
| SEC-05 | Duplicate username audit | Zero duplicate groups | PASS - empty baseline |
| SEC-06 | Incomplete account audit | Zero incomplete accounts | PASS - empty baseline |
| SEC-07 | User relationships | Six foreign-key references | PASS |
| SEC-08 | Temporary account creation | Test account retrieved | PASS |
| SEC-09 | Email lookup | One matching account | PASS |
| SEC-10 | Account rollback | Zero remaining test accounts | PASS |
| SEC-11 | Password hash format | Synthetic BCrypt format and 60-character length verified | PASS - SQL |
| SEC-12 | Default role assignment | Temporary account received CUSTOMER role | PASS - SQL |
| SEC-13 | Valid application login | Integrated testing required | Pending |
| SEC-14 | Invalid application login | Integrated testing required | Pending |
| SEC-15 | Unauthenticated page access | Integrated testing required | Pending |
| SEC-16 | Registration accessibility | Integrated testing required | Pending |
| SEC-17 | Logout and session termination | Integrated testing required | Pending |

## Additional Regression Results

- Toy Charger original price confirmed at 19.99.
- Five original products preserved.
- Fifty original inventory units preserved.
- Temporary product successfully removed.
- Temporary account successfully rolled back.

## Testing Limitations

SQL-level tests do not replace application-level tests.
The empty users table prevents conclusions about the
password quality of existing registered users.

Transactional CRUD testing verifies database operations
but does not establish committed persistence across
independent application sessions.

All applicable application test cases must be executed
again against the integrated Milestone 6 application.


