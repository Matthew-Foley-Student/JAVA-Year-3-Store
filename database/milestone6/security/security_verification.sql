-- CST-339 CLC Milestone 6
-- AI Toy Store Security Verification
-- Author: Dominick J. Spegnolo
-- Purpose: Read-only database security validation.

USE ai_toy_store;

-- Verify database table count.
SELECT COUNT(*) AS total_tables
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'ai_toy_store'
AND TABLE_TYPE = 'BASE TABLE';

-- Verify authentication column definitions.
SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE,
       COLUMN_DEFAULT, COLUMN_KEY
FROM information_schema.COLUMNS
WHERE TABLE_SCHEMA = 'ai_toy_store'
AND TABLE_NAME = 'users'
ORDER BY ORDINAL_POSITION;

-- Verify account indexes.
SELECT INDEX_NAME, COLUMN_NAME, NON_UNIQUE
FROM information_schema.STATISTICS
WHERE TABLE_SCHEMA = 'ai_toy_store'
AND TABLE_NAME = 'users';

-- Verify relationships referencing users.
SELECT TABLE_NAME, COLUMN_NAME,
       REFERENCED_TABLE_NAME, REFERENCED_COLUMN_NAME
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'ai_toy_store'
AND REFERENCED_TABLE_NAME = 'users'
ORDER BY TABLE_NAME;

-- Verify registered accounts and BCrypt formatting.
SELECT COUNT(*) AS registered_users,
       COALESCE(SUM(password_hash REGEXP
       '^[$]2[aby][$][0-9]{2}[$][./A-Za-z0-9]{53}$'), 0)
       AS bcrypt_formatted_passwords
FROM users;

-- Verify account role distribution.
SELECT role, COUNT(*) AS account_count
FROM users
GROUP BY role;

-- Detect duplicate email addresses.
SELECT COUNT(*) AS duplicate_email_groups
FROM (
    SELECT email
    FROM users
    GROUP BY email
    HAVING COUNT(*) > 1
) AS duplicates;

-- Detect duplicate usernames.
SELECT COUNT(*) AS duplicate_username_groups
FROM (
    SELECT username
    FROM users
    WHERE username IS NOT NULL
    AND TRIM(username) <> ''
    GROUP BY username
    HAVING COUNT(*) > 1
) AS duplicates;

-- Detect incomplete authentication records.
SELECT COUNT(*) AS incomplete_accounts
FROM users
WHERE email IS NULL
OR TRIM(email) = ''
OR password_hash IS NULL
OR TRIM(password_hash) = ''
OR role IS NULL
OR TRIM(role) = '';

-- Verify all foreign-key column references.
SELECT COUNT(*) AS foreign_key_column_references
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'ai_toy_store'
AND REFERENCED_TABLE_NAME IS NOT NULL;

-- Verify existing products and inventory.
SELECT p.product_id, p.product_name, p.price,
       p.active, i.quantity_on_hand
FROM products p
LEFT JOIN inventory i
ON p.product_id = i.product_id
ORDER BY p.product_id;

-- Verify temporary account cleanup.
SELECT COUNT(*) AS remaining_test_accounts
FROM users
WHERE email LIKE 'm6-%@example.invalid';

-- Verify temporary product cleanup.
SELECT COUNT(*) AS remaining_test_products
FROM products
WHERE sku LIKE 'M6-TEST-%'
OR sku = 'M5-DB-TEST-001';
