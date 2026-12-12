-- CST-339 CLC Milestone 6
-- Transactional Authentication Storage Test
-- Author: Dominick J. Spegnolo
-- Purpose: Verify account storage, email lookup,
-- default role assignment and transaction cleanup.
-- The synthetic hash is for storage-format testing only.

USE ai_toy_store;

START TRANSACTION;

-- Generate a unique temporary account identifier.
SET @test_email = CONCAT(
    'm6-', UUID(), '@example.invalid'
);

-- Generate a synthetic BCrypt-shaped test value.
-- This is not a usable authentication credential.
SET @test_hash = CONCAT('$2a$10$', REPEAT('A', 53));

-- Insert temporary account without specifying role.
INSERT INTO users (
    email,
    password_hash,
    first_name,
    last_name
)
VALUES (
    @test_email,
    @test_hash,
    'Milestone6',
    'SecurityTest'
);

-- Verify account storage, hash format and default role.
SELECT
    user_id,
    email,
    CHAR_LENGTH(password_hash) AS hash_length,
    CASE
        WHEN password_hash REGEXP
        '^[$]2[aby][$][0-9]{2}[$][./A-Za-z0-9]{53}$'
        THEN 'PASS'
        ELSE 'FAIL'
    END AS hash_format_test,
    role,
    CASE
        WHEN role = 'CUSTOMER' THEN 'PASS'
        ELSE 'FAIL'
    END AS default_role_test
FROM users
WHERE email = @test_email;

-- Verify unique email-based account retrieval.
SELECT COUNT(*) AS matching_accounts,
       CASE
           WHEN COUNT(*) = 1 THEN 'PASS'
           ELSE 'FAIL'
       END AS email_lookup_test
FROM users
WHERE email = @test_email;

-- Remove temporary test data.
ROLLBACK;

-- Verify transaction cleanup.
SELECT COUNT(*) AS remaining_test_accounts,
       CASE
           WHEN COUNT(*) = 0 THEN 'PASS'
           ELSE 'FAIL'
       END AS rollback_test
FROM users
WHERE email = @test_email;
