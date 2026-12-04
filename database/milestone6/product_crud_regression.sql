-- =====================================================
-- CST-339 CLC Milestone 6
-- AI Toy Store Database CRUD Regression Test
-- Purpose: Validate product creation, retrieval,
--          price modification, deletion and cleanup.
-- =====================================================

USE ai_toy_store;

-- Begin isolated test transaction.
START TRANSACTION;

-- Generate a unique SKU for the temporary product.
SET @test_sku = CONCAT('M6-TEST-', UUID());

-- Reuse an existing valid product category.
SET @category_id = (
    SELECT category_id
    FROM products
    ORDER BY product_id
    LIMIT 1
);

-- DB-04: Create temporary product.
INSERT INTO products (
    category_id,
    sku,
    product_name,
    description,
    price,
    active,
    is_featured
)
VALUES (
    @category_id,
    @test_sku,
    'Milestone 6 Test Product',
    'Temporary database regression test',
    19.99,
    1,
    0
);

-- Verify successful product creation.
SELECT
    product_id,
    product_name,
    price,
    'DB-04: Product Creation' AS test_case,
    'PASS' AS test_result
FROM products
WHERE sku = @test_sku;

-- DB-03: Update temporary product price.
UPDATE products
SET price = 24.99
WHERE sku = @test_sku;

-- Verify successful price modification.
SELECT
    product_name,
    price,
    'DB-03: Price Update' AS test_case,
    CASE
        WHEN price = 24.99 THEN 'PASS'
        ELSE 'FAIL'
    END AS test_result
FROM products
WHERE sku = @test_sku;

-- DB-05: Delete temporary product.
DELETE FROM products
WHERE sku = @test_sku;

-- Verify successful deletion.
SELECT
    COUNT(*) AS remaining_test_products,
    'DB-05: Product Deletion' AS test_case,
    CASE
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END AS test_result
FROM products
WHERE sku = @test_sku;

-- Roll back the entire test transaction.
ROLLBACK;

-- Verify original product and inventory preservation.
SELECT
    p.product_id,
    p.product_name,
    p.price,
    i.quantity_on_hand
FROM products p
LEFT JOIN inventory i
    ON p.product_id = i.product_id
ORDER BY p.product_id;

-- Verify no temporary product remains.
SELECT
    COUNT(*) AS remaining_test_products,
    CASE
        WHEN COUNT(*) = 0 THEN 'PASS'
        ELSE 'FAIL'
    END AS final_cleanup_test
FROM products
WHERE sku = @test_sku;