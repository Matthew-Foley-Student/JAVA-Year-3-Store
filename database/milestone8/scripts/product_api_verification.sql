-- ============================================================
-- CST-339 CLC Milestone 7
-- AI Toy Store - REST API Database Verification
-- Author: Dominick J. Spegnolo
-- Purpose: Verify database support for REST product retrieval.
-- Database: MySQL 8.0
-- Safety: Read-only verification. No records are modified.
-- ============================================================

USE ai_toy_store;

-- DB7-01: Verify database connectivity and server version.
SELECT
    DATABASE() AS database_name,
    VERSION() AS mysql_version,
    NOW() AS execution_timestamp;

-- DB7-02: Verify database table count.
SELECT
    COUNT(*) AS total_tables,
    CASE
        WHEN COUNT(*) = 22 THEN 'PASS'
        ELSE 'REVIEW'
    END AS test_status
FROM information_schema.tables
WHERE table_schema = 'ai_toy_store'
AND table_type = 'BASE TABLE';

-- DB7-03: Verify retrieval of all products.
SELECT
    product_id,
    category_id,
    sku,
    product_name,
    description,
    price,
    active,
    created_at,
    release_date,
    is_featured
FROM products
ORDER BY product_id;

-- DB7-04: Verify product availability.
SELECT
    COUNT(*) AS total_products,
    CASE
        WHEN COUNT(*) > 0 THEN 'PASS'
        ELSE 'REVIEW'
    END AS test_status
FROM products;

-- DB7-05: Select an existing product identifier.
SET @existing_product_id = (
    SELECT MIN(product_id) FROM products
);

-- Verify retrieval of one desired product.
SELECT
    product_id,
    category_id,
    sku,
    product_name,
    description,
    price,
    active,
    created_at,
    release_date,
    is_featured
FROM products
WHERE product_id = @existing_product_id;

-- DB7-06: Verify exactly one matching product.
SELECT
    COUNT(*) AS matching_products,
    CASE
        WHEN COUNT(*) = 1 THEN 'PASS'
        ELSE 'FAIL'
    END AS test_status
FROM products
WHERE product_id = @existing_product_id;

-- DB7-07: Verify nonexistent product handling.
SET @missing_product_id = (
    SELECT COALESCE(MAX(product_id), 0) + 1
    FROM products
);

SELECT
    @missing_product_id AS requested_product_id,
    COUNT(*) AS matching_products,
    CASE
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END AS test_status
FROM products
WHERE product_id = @missing_product_id;

-- DB7-08: Verify product price integrity.
SELECT
    COUNT(*) AS invalid_prices,
    CASE
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END AS test_status
FROM products
WHERE price < 0 OR price IS NULL;

-- DB7-09: Verify SKU uniqueness.
SELECT
    COUNT(*) AS duplicate_sku_groups,
    CASE
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END AS test_status
FROM (
    SELECT sku
    FROM products
    GROUP BY sku
    HAVING COUNT(*) > 1
) AS duplicates;

-- DB7-10: Verify product category relationships.
SELECT
    COUNT(*) AS orphaned_products,
    CASE
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END AS test_status
FROM products p
LEFT JOIN categories c
    ON p.category_id = c.category_id
WHERE c.category_id IS NULL;

-- DB7-11: Verify available product indexes.
SHOW INDEX FROM products;

-- DB7-12: Inspect individual product retrieval efficiency.
EXPLAIN
SELECT
    product_id,
    product_name,
    sku,
    price
FROM products
WHERE product_id = @existing_product_id;

-- Verification completion marker.
SELECT 'Milestone 7 product verification completed'
AS execution_status;
