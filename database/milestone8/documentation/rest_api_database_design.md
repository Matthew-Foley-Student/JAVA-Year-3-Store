# REST API Database Design

## Architecture

REST Client
    -> Spring Security
    -> ProductRestService
    -> ProductService
    -> ProductDataService
    -> JdbcTemplate
    -> MySQL

## Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/products | Retrieve active products |
| GET | /api/products/{id} | Retrieve one active product |

## Authentication

Both endpoints require HTTP Basic authentication.
Spring Security loads user information from MySQL
and validates passwords using BCrypt.

CUSTOMER and ADMIN accounts can read the product catalog.

API requests use stateless session management.

Production deployments should require HTTPS.

## Database Mapping

| API Field | Database Source |
|---|---|
| id | products.product_id |
| sku | products.sku |
| name | products.product_name |
| description | products.description |
| price | products.price |
| categoryId | categories.category_id |
| categoryName | categories.category_name |
| featured | products.is_featured |
| releaseDate | products.release_date |
| stock | inventory.quantity_on_hand |

## Response Codes

- 200: Successful retrieval.
- 401: Missing or invalid authentication.
- 404: Requested active product does not exist.

## Sorting

Supported sort options:

- name
- price-low
- price-high

## Documentation

The reviewed backend contains an OpenAPI 3.0.3
specification at docs/openapi.yaml.

The API implementation and specification were inspected
during Milestone 8. Fresh live HTTP endpoint testing
remains unconfirmed.

Administrative product writes are handled through the
web application, not through these REST endpoints.
