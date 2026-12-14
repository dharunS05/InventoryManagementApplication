# EMart Project Context

Use this file as the working context for AI assistants generating or reviewing code for this repository. It describes the project structure and behavior observed in the source on 2026-12-12. The Java source and `pom.xml` are authoritative if this file becomes stale.

## Project identity

- **Project:** EMart, a Java REST API for a small e-commerce catalog and order workflow.
- **Build:** Maven Wrapper.
- **Language/runtime:** Java 21.
- **Framework:** Spring Boot 4.2.0, Spring MVC, Spring Data JPA, Hibernate.
- **Database:** MySQL.
- **Application name:** `EMart`.
- **Default HTTP port:** `8081`.
- **Java base package:** `com.Ekart.EMart` (case-sensitive; preserve this spelling in package declarations and imports).
- **Main class:** `src/main/java/com/Ekart/EMart/EMartApplication.java`.
- **Current API paths:** product routes use `/api/products`; order routes use `/apis/orders`; review routes use `/apis/review`.

The repository contains a backend API, local product image assets, Maven configuration, and a static frontend under `src/main/resources/static/` (inventory dashboard, storefront, and order management pages).

## Technology and dependencies

Dependencies declared in `pom.xml` include:

- Spring Boot Data JPA and Spring MVC starters.
- Spring Boot Validation starter.
- Spring Security starter (the application excludes its auto-configuration; see Security below).
- MySQL Connector/J at runtime.
- Springdoc OpenAPI WebMVC UI starter, version `3.2.1`.
- Lombok (optional).
- Spring Boot test starters for JPA, Security, Validation, and WebMVC.
- `java-dotenv` version `5.2.2`.
- Spring Boot DevTools (optional/runtime).

The Springdoc dependency typically exposes OpenAPI JSON and Swagger UI endpoints. Confirm the exact endpoint behavior against this app's effective configuration before relying on it.

## Source map

All Java source is under `src/main/java/com/Ekart/EMart/`:

| Path | Purpose |
| --- | --- |
| `EMartApplication.java` | Spring Boot entry point; loads optional `.env` values for the database and sets matching system properties. |
| `controller/` | HTTP endpoint mappings: products, reviews, and orders. |
| `service/` | Catalog mapping/search and CRUD, review operations, and transactional order creation. |
| `repository/` | Spring Data JPA repositories for products, reviews, and orders. |
| `entity/` | Hibernate entities and persistence relationships. |
| `dto/` | API request/response types. Prefer DTOs for new API contracts. |
| `specification/ProductSpecification.java` | Composable category, price, keyword, and rating search predicates. |
| `exception/` | Domain exceptions and `GlobalExceptionHandler` using Spring `ProblemDetail`. |
| `seeding/ProductSeed.java` | Adds ten sample products only when the product table is empty. |

Other important paths:

- `src/main/resources/application.properties` — default profile configuration.
- `src/main/resources/application-prod.properties` — `prod` profile configuration.
- `src/test/java/com/Ekart/EMart/EMartApplicationTests.java` — current context-load test.
- `uploads/products/` — local sample product images (runtime/static media is configured relative to the process working directory).
- `Documentation/` — project guide and production-improvement procedure.
- `.env` — local database configuration may exist here. **Do not read, quote, copy, commit, or request its values for AI context.**

## Architecture and implementation patterns

The intended call flow is:

```text
HTTP request
  → controller (route and binding)
  → service (business rules and DTO mapping)
  → repository (Spring Data JPA)
  → entity / MySQL
```

Use the existing `controller`, `service`, `repository`, `entity`, `dto`, `specification`, and `exception` packages. Keep database/business logic in services rather than controllers. Use repositories for persistence. Use DTOs for request/response boundaries and avoid exposing JPA entities directly in new routes.

Existing code mixes constructor injection (notably `ProductService`) and field injection (`@Autowired` in some controllers and `OrderService`). Follow nearby style for a small localized edit; for new code, constructor injection is preferable when it does not create a disruptive refactor. Several entities use Lombok `@Data`; others use explicit accessors. Inspect the target class before assuming generated methods exist.

## Current API surface

These are the mappings found in the current controllers. Paths are case-sensitive. The `/api` and `/apis` prefixes are inconsistent in the code and should not be silently renamed as part of an unrelated change.

### Product routes — `ProductController`

Base path: `/api/products`

| Method | Path | Parameters/body | Current behavior |
| --- | --- | --- | --- |
| `GET` | `/api/products` | Query: `page` (default `0`), `size` (default `5`) | Returns `{ "noOfProducts": <total>, "products": [ProductDto...] }`. No explicit page-size cap or sort is implemented. |
| `GET` | `/api/products/{id}` | Path: numeric product ID | Returns a `Product` entity directly. Missing product throws `ProductNotFoundException`. |
| `GET` | `/api/products/search` | Optional `category`, `minPrice`, `maxPrice`, `keyword`; `rating` defaults to `1.0` | Returns matching product entities. Category is exact-match; price bounds are inclusive; rating is a minimum. |
| `POST` | `/api/products/add` | JSON `ProductUpdateRequest`; controller uses `@Valid` | Creates a product and returns `ProductDto`. |
| `POST` | `/api/products/addbulk` | JSON `{ "products": [ProductUpdateRequest, ...] }` | Saves a batch and returns a text message. The controller currently does not apply `@Valid` to the batch request. |
| `PATCH` | `/api/products/update` | JSON `UpdateProductRequest` including `productID`; controller uses `@Valid` | Partially updates non-null/non-blank fields and returns `ProductDto`. |
| `DELETE` | `/api/products/delete` | `ProductRemoveReq` parameter with `productId`; controller does not declare `@RequestBody` | Deletes one product and returns a text message. Check Spring MVC binding before treating this as a JSON-body endpoint. |
| `DELETE` | `/api/products/deleteall` | No body | Deletes every product and returns a text message. Destructive operation. |

`ProductUpdateRequest` is used for product creation and bulk add. It contains product data and optional image DTOs; its `productID` field has a positive constraint but is not used by the current create mapping. `UpdateProductRequest` is a partial-update DTO. It also contains `productID`, which identifies the product in the request body rather than in the URL.

### Review routes — `ProductReviewController`

Base path: `/apis/review`

| Method | Path | Parameters/body | Current behavior |
| --- | --- | --- | --- |
| `POST` | `/apis/review` | JSON `ProductReviewDto` | Creates a review and returns HTTP 201 with a message. The method currently does **not** use `@Valid`. |
| `PUT` | `/apis/review/{reviewId}` | Path review ID; JSON `ProductReviewResponseDto`; `@Valid` is applied | Updates the review comment and rating; returns a review response DTO. The DTO includes response fields as well as mutable fields; inspect mappings before changing its contract. |
| `DELETE` | `/apis/review/{reviewId}` | Path review ID | Deletes the review; returns HTTP 204. |

Review ratings are intended to be between 1 and 5, and comments have a 1000-character limit on the DTOs that declare those constraints. Creating a review currently does not recalculate `Product.rating` or `Product.numOfReview`.

### Order routes — `OrderController`

Base path: `/apis/orders`

| Method | Path | Parameters/body | Current behavior |
| --- | --- | --- | --- |
| `POST` | `/apis/orders/create` | JSON `CreateOrderRequest` with `orderlist` entries containing `productId` and `quantity` | Creates an order; returns reference ID, status, item total, tax, and total. |
| `GET` | `/apis/orders` | No parameters | Returns all order summaries, newest database ID first. |
| `GET` | `/apis/orders/{refid}` | Path: reference ID | Returns order lines and totals. Missing reference maps to a `ReferenceIdNotFoundException`. |
| `PATCH` | `/apis/orders/{refid}/status` | JSON `{ "status": "PENDING|COMPLETED|REJECTED|CANCELLED" }` | Updates a pending order; cancellation or rejection returns reserved units to product stock. Terminal orders cannot be changed to a different status. |
| `DELETE` | `/apis/orders/{refid}` | Path: reference ID | Deletes an order; pending order units are returned to stock. Returns HTTP 204. |

`OrderService.createOrder` is transactional. It rejects an empty line list, resolves each product from the database, uses the database product name and price, checks requested quantity against current stock, and decrements stock. It calculates with `BigDecimal` totals. Current tax is zero and status begins as `pending`. An image is optional for order creation. The request/controller path does not currently apply nested Bean Validation to order lines.

The static storefront loads products with `/api/products/search?rating=0` and creates orders through `/apis/orders/create`. The management page lists, updates pending order status, and deletes orders through the order routes above. The storefront currently records order reference and line-item data; the order model does not store customer contact details.

## Data model

| Entity | Main fields | Relationships |
| --- | --- | --- |
| `Product` | Generated ID, name, `Double` price, description, category, seller, `Double` rating, review count, stock | One-to-many images and reviews; cascade-all and orphan removal. |
| `ProductImage` | Generated ID, `publicId`, URL | Many-to-one product. Sample paths are stored as `publicId`; URL paths are under `/uploads`. |
| `ProductRating` | Generated ID, comment, rating | Many-to-one product; product back-reference is ignored by Jackson. |
| `Orders` | Generated ID, item list, `BigDecimal` item total/tax/total, status, reference ID | One-to-many order lines with cascade-all and orphan removal. |
| `OrderItem` | Generated ID, name, quantity, `Double` price, image | Many-to-one product. |

JPA owns schema mapping. `ddl-auto=update` is currently configured; no versioned Flyway/Liquibase migration files were found. Verify inferred table/column names against the live schema before writing SQL or migrations. Monetary types are mixed (`Product`/`OrderItem` use `Double`; order totals use `BigDecimal`); do not assume monetary precision is fully standardized.

## Search behavior

`ProductSpecification` composes optional filters:

- `hasCategory`: exact category equality; omitted or blank category adds no predicate.
- `priceFilter`: inclusive `>= minPrice`, `<= maxPrice`, or `between` when both are supplied.
- `keywordFilter`: `LIKE` against name or description. The input is lowercased, while the entity field is not explicitly lowercased; actual case behavior may depend on the MySQL collation.
- `ratingFilter`: product rating `>= rating`; controller default is `1.0`.

Search currently returns all matches without paging. Avoid changing predicate semantics without updating API docs and tests.

## Configuration and run commands

The default `application.properties` reads `DB_URL`, `DB_USER`, and `DB_PASS` placeholders and uses MySQL. The entry point also loads a root `.env` if it is present. Both profiles set port `8081`, static resource locations `classpath:/static/` and `file:uploads/`, and `spring.jpa.hibernate.ddl-auto=update`. Default settings enable SQL logging; the prod profile disables it.

**Do not put credential values in this file.** The inspected `application-prod.properties` currently contains literal local database credentials. Never copy those values into an answer, generated config, or documentation. Move secrets to environment/secret management and replace those literals before production use. The current `.gitignore` does not list `.env`; ensure it is excluded and not tracked before sharing the repository.

Typical local commands from the project root (after configuring a local MySQL database and safe environment variables):

```powershell
.\mvnw.cmd spring-boot:run
.\mvnw.cmd test
.\mvnw.cmd clean package
```

The project was not built or tested while writing this context. The test source currently contains only a Spring context-load test.

## Error handling

`exception/GlobalExceptionHandler.java` returns Spring `ProblemDetail` responses for:

- `ProductNotFoundException` → 404.
- `ReferenceIdNotFoundException` → 404.
- `ReviewNotFoundException` → 404.
- `EmptyOrderException` → 400.
- `InsufficientStockException` → 409.

Not every `ProductException` subclass has an explicit handler. Preserve existing status behavior when adding exceptions and extend the global handler for new domain errors rather than returning ad hoc strings or leaking stack traces.

## Security and operational constraints

- Spring Security is a declared dependency, but `EMartApplication` excludes Spring Security auto-configuration. No replacement security config was found. Treat the current HTTP API as lacking application-level authentication/authorization unless the source has since changed.
- Product delete-all is exposed as an API route. Do not invoke destructive APIs during examples or tests against a real database.
- The production profile has unsafe hard-coded credentials and schema auto-update. Do not present it as production-ready.
- Product media is local-file based and relative to process working directory; it is not shared/durable storage for multi-instance deployment.
- No migration tool or deployment manifest was found.
- OpenAPI support is included, but Swagger/OpenAPI documentation being exposed does not provide authentication or route security.

## Guidance for AI code generation

When asked to change this project:

1. Inspect the relevant current Java files and `pom.xml` first; this context may lag behind code changes.
2. Keep package capitalization exactly `com.Ekart.EMart` and follow the existing Maven/Spring Boot stack unless the user requests a migration.
3. Preserve existing paths and JSON contracts for unrelated work. If a route or DTO must change, update callers and document the breaking change.
4. Put business rules in services, persistence access in repositories, validation on DTOs and controller request boundaries, and API mapping in controllers/DTO converters.
5. Prefer small focused changes. Provide complete file paths and full imports for new classes. Do not invent classes, fields, dependencies, schema tables, frontend code, or configuration that has not been added.
6. For order logic, use authoritative product data; consider transaction/stock behavior and edge cases such as missing images, invalid quantities, empty requests, and concurrent orders.
7. Never request, display, or include `.env` contents, passwords, API keys, or customer data in generated output.
8. State assumptions, summarize changed files, and give relevant Maven verification commands. Do not claim tests passed unless they were actually run.

## Keep this context current

When API routes, DTOs, entities, configuration, or operational behavior changes, update this file in the same change. Use source code and tests as the final authority; remove stale statements rather than keeping conflicting descriptions.
