# CST-339 CLC Milestone 6
## AI Toy Store - Database Security and Verification

Author: Dominick J. Spegnolo
Course: CST-339 Programming in Java III
University: Grand Canyon University
Date: November 28, 2026
Role: Database Development and Verification

## Overview

This milestone validates the existing MySQL database
architecture for integration with Spring Security.

The database retains its existing 22-table relational
architecture while supporting account authentication,
password hash storage, user roles, product management,
and referential integrity.

## Completed Database Tasks

- Reviewed the existing database architecture.
- Verified authentication-related user columns.
- Verified unique email and primary key indexes.
- Inspected foreign-key relationships.
- Tested temporary account creation.
- Verified email-based account retrieval.
- Verified transaction rollback and account cleanup.
- Executed database-level product CRUD regression tests.
- Confirmed preservation of existing product records.
- Confirmed preservation of inventory quantities.
- Verified restoration of the Toy Charger price.
- Prepared database security documentation.

## Verified Results

- Database tables: 22
- Foreign-key column references: 23
- Foreign-key references to users: 6
- Original products preserved: 5
- Original inventory units preserved: 50
- Remaining temporary test accounts: 0
- Remaining temporary CRUD test products: 0
- Observed SQL execution errors: 0

## Environment

- MySQL Server 8.0.46
- MySQL Workbench
- Spring Boot
- Git and GitHub
- Database: ai_toy_store

## Repository Organization

- documentation/: Design and testing documentation.
- security/: Authentication verification scripts.
- evidence/screenshots/: Database execution evidence.
- product_crud_regression.sql: Transactional CRUD tests.

## Existing Database Design

The Milestone 4 ER diagram and DDL scripts remain the
database design baseline. No structural changes were
required by the database tests performed in Milestone 6.

## Integration Status

Database-level verification has been performed.
Spring Security authentication, password matching,
protected-page redirects, and application-level testing
require confirmation in the integrated application.

## Final Authentication Storage Results

- Temporary account creation: PASS
- Password hash length: 60 characters
- Synthetic BCrypt format validation: PASS
- Default CUSTOMER role assignment: PASS
- Email lookup: PASS
- Transaction rollback: PASS
- Remaining temporary authentication accounts: 0
- Remaining temporary product records: 0
- Final product retrieval: 5 records

These results verify database storage behavior.
Actual password matching and Spring Security authentication
remain application-level integration requirements.

## Final Authentication Storage Results

- Temporary account creation: PASS
- Password hash length: 60 characters
- Synthetic BCrypt format validation: PASS
- Default CUSTOMER role assignment: PASS
- Email lookup: PASS
- Transaction rollback: PASS
- Remaining temporary authentication accounts: 0
- Remaining temporary product records: 0
- Final product retrieval: 5 records

These results verify database storage behavior.
Actual password matching and Spring Security authentication
remain application-level integration requirements.
