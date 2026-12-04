# Milestone 6 - Database Design Report Contribution

Contributor: Dominick J. Spegnolo
Responsibility: Database Development and Verification

## Tasks Completed

The database component of Milestone 6 focused on
validating the existing relational architecture for
Spring Security integration and executing database
regression tests.

The existing users table was inspected to confirm
support for email-based authentication, password hash
storage, account identifiers, and user roles.

Primary key and unique email indexes were verified,
along with six foreign-key references to the users table.

## Technical Implementation

The existing database architecture was preserved rather
than introducing unnecessary structural modifications.

A temporary account was inserted and retrieved using its
unique email address. The transaction was rolled back,
and subsequent verification confirmed that no temporary
account remained.

Product regression testing successfully demonstrated
creation, retrieval, price modification, deletion,
and transaction cleanup.

The original five product records and fifty inventory
units were preserved. The Toy Charger price was
confirmed at its original value of 19.99.

## Results

Database verification confirmed 22 tables and 23
foreign-key column references. No SQL execution errors
were observed in the provided execution evidence.

## Planning and Schedule

| Task | Date | Status |
|---|---|---|
| Database architecture review | Nov 28 | Complete |
| Authentication schema verification | Nov 28 | Complete |
| Relationship and index verification | Nov 28 | Complete |
| Account lookup and rollback testing | Nov 28 | Complete |
| Database regression testing | Nov 28 | Complete |
| Product CRUD testing | Nov 28 | Complete |
| Database documentation | Nov 28 | Prepared |
| Evidence organization | Nov 28 | Pending verification |
| Peer review | TBD | Pending |
| Repository integration | TBD | Pending |

## What I Learned

This milestone strengthened my understanding of the
relationship between relational database design and
application-level security.

I learned how authentication identifiers, password hash
storage, authorization roles, and database constraints
support secure application development.

Transactional regression testing also demonstrated how
database operations can be validated while preserving
existing application data.

## Remaining Integration Requirements

The application team must verify actual Spring Security
authentication, password matching, registration, secured
page redirects, logout, and application-level regression
tests.

Peer code review and final integration approval must
also be completed before the team submission.

## Final Authentication Verification

The transactional authentication storage test confirmed
successful temporary account creation, 60-character
BCrypt-shaped password storage, default CUSTOMER role
assignment, unique email retrieval, and rollback.

All observed authentication storage checks passed.
The temporary account was successfully removed.

Final database verification returned five product records
and zero remaining temporary test products.

## Final Authentication Verification

The transactional authentication storage test confirmed
successful temporary account creation, 60-character
BCrypt-shaped password storage, default CUSTOMER role
assignment, unique email retrieval, and rollback.

All observed authentication storage checks passed.
The temporary account was successfully removed.

Final database verification returned five product records
and zero remaining temporary test products.
