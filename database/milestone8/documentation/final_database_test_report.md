# Final Database Regression Test Report

**Student:** Dominick J. Spegnolo
**Project:** AI Toy Store
**Milestone:** 8
**Final testing date:** December 12, 2026

## Test Environment

- MySQL 8.0.46
- Java 17
- Spring Boot 2.7.18
- Database: ai_toy_store
- Backend commit: cc20b28

## Regression Results

| ID | Test | Actual Result | Status |
|---|---|---|---|
| DB-01 | Application startup | Spring Boot started with database-backed services | PASS |
| DB-02 | Product retrieval | Five original products displayed | PASS |
| DB-03 | Product update | Updated product price persisted in MySQL | PASS |
| DB-04 | Product creation | Product ID 11 and inventory successfully created | PASS |
| DB-05 | Product deletion | Test product and inventory removed | PASS |
| DB-06 | Schema verification | 22 tables confirmed | PASS |
| DB-07 | Foreign-key verification | 23 foreign keys confirmed | PASS |
| DB-08 | Inventory verification | Five original products with quantity 10 each | PASS |

## Product Creation Test

- Product ID: 11
- SKU: M8-DB-TEST-001
- Name: Milestone 8 Test Product
- Price: 29.99
- Quantity: 15
- Active: Yes

Creation increased the product and inventory counts
from five to six.

## Product Deletion Test

- Remaining test products: 0
- Remaining test inventory records: 0
- Final product count: 5
- Final inventory count: 5
- Orphaned inventory records: 0

## Final Original Product Data

| ID | Product | Price | Quantity |
|---|---|---:|---:|
| 1 | Toy Charger | 19.99 | 10 |
| 2 | AI Robot Dog | 149.99 | 10 |
| 3 | AI Robot Cat | 139.99 | 10 |
| 4 | AI Doll | 129.99 | 10 |
| 5 | Brand Mug | 14.99 | 10 |

## Additional Security Verification

- Account registration persisted successfully.
- Password hash format was consistent with BCrypt.
- Customer access to administrative pages was denied.
- Temporary administrator permissions were restored.
- Final customer authorization verification passed.

## Cleanup and Exceptions

Earlier application-level attempts to restore the Toy
Charger price did not produce the expected value.

The original price was restored directly through SQL.
This was a cleanup operation, not an additional
application-level update test.

The temporary test product was deleted. The test account
remains in the database with CUSTOMER permissions.

## Final Results

- Total mandatory database tests: 8
- Passed: 8
- Failed: 0
- Pass rate: 100 percent

These results apply to the tested database contribution
and do not establish that every team-wide test passed.
