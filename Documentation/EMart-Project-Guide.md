# EMart — Project and Operations Guide

This guide documents the EMart Maven project linked to the Eclipse workspace. It describes the behavior visible in the current source tree; it does not imply that production security, deployment automation, or operational controls have already been implemented.

## 1. Project overview

EMart is a Spring Boot REST API for browsing a seeded product catalog, searching products, submitting product reviews, and creating or retrieving orders by reference ID. It uses Spring MVC, Spring Data JPA/Hibernate, and MySQL. The application listens on port `8081` by default.

| Area | Current implementation |
| --- | --- |
| Runtime | Java 21; Spring Boot parent version 4.2.0 in `pom.xml` |
| Build | Maven Wrapper (`mvnw` / `mvnw.cmd`) |
| Persistence | MySQL through Spring Data JPA |
| API style | JSON REST controllers |
| Catalog | Read/list, detail, filter/search; sample data seeded when the product table is empty |
| Orders | Create order and retrieve by generated reference ID |
| Reviews | Add a rating/comment to a product |
| Images | Product image metadata in the database; image files served from local `uploads/` |

## 2. Architecture and source map

The code follows a small layered Spring application:

```text
HTTP clients
    └── controller/       REST routes and request/response binding
          └── service/    Product search, DTO conversion, order workflows
                └── repository/ Spring Data JPA queries
                      └── entity/  Hibernate-managed MySQL records
```

Important packages under `src/main/java/com/Ekart/EMart/`:

| Package/file | Responsibility |
| --- | --- |
| `EMartApplication.java` | Application entry point; reads `DB_URL`, `DB_USER`, `DB_PASS` from a `.env` file when present and sets system properties before starting Spring |
| `controller/` | Product, order, and review HTTP endpoints |
| `service/` | Catalog pagination/mapping, product search, review persistence, and order creation/retrieval |
| `repository/` | JPA repositories; product repository also supports Specifications |
| `entity/` | `Product`, `ProductImage`, `ProductRating`, `Orders`, and `OrderItem` persistence models |
| `dto/` | Request and response objects, including product listing and order payloads |
| `specification/ProductSpecification.java` | Optional category, price, keyword, and minimum-rating predicates |
| `seeding/ProductSeed.java` | Inserts ten demonstration products only when the product table is empty |
| `src/main/resources/application*.properties` | Datasource, JPA, port, and static upload configuration |
| `src/test/java/.../EMartApplicationTests.java` | A Spring context-load test |

## 3. API reference

The controllers do not declare a common `/api/v1` prefix. Paths below are the current paths, including the existing `/api` versus `/apis` spelling difference. Send and receive JSON unless noted.

### Products

| Method and path | Query/path parameters | Behavior |
| --- | --- | --- |
| `GET /api/products` | `page` (default `0`), `size` (default `5`) | Returns a JSON object containing `noOfProducts` (total matching catalog count) and `products` (the current page as product DTOs). |
| `GET /api/products/{id}` | `id` (numeric product ID) | Returns the matching product entity. A missing ID currently becomes an unhandled runtime exception rather than a documented 404 response. |
| `GET /api/products/search` | Optional `category`, `minPrice`, `maxPrice`, `keyword`, `rating` (default `1.0`) | Returns a list of matching product entities. Price bounds are inclusive; rating means “at least.” |

Example:

```http
GET http://localhost:8081/api/products?page=0&size=5
GET http://localhost:8081/api/products/search?category=Phones&minPrice=500&maxPrice=900&keyword=apple&rating=4
```

Product list DTO fields are `id`, `name`, `price`, `description`, `category`, `seller`, `rating`, `numOfReview`, `stock`, `images`, and `review`. Each image DTO contains `url`; each review DTO contains `id`, `productId`, `rating`, and `comment`.

### Orders

| Method and path | Behavior |
| --- | --- |
| `POST /apis/orders/create` | Creates an order from the supplied `orderlist` and returns `{ "referenceId": "..." }`. |
| `GET /apis/orders/{refid}` | Retrieves order lines, status, and totals for the reference ID. Missing references produce HTTP 404 via `ResponseStatusException`. |

Create request shape:

```json
{
  "orderlist": [
    {
      "productId": 1,
      "name": "Apple iPhone 15",
      "quantity": 1,
      "price": 799.0,
      "image": "/uploads/products/1.jpg"
    }
  ]
}
```

The current service sets status to `Pending`, uses a fixed tax amount of `10.0`, and calculates the item total from request-supplied prices and quantities. It verifies that each product ID exists, but it does not currently reserve/decrement stock or take item prices from the database. Treat this route as a project/demo order workflow, not as a payment or inventory-safe checkout.

### Reviews

| Method and path | Behavior |
| --- | --- |
| `POST /apis/review/addreview` | Saves a review and returns HTTP 201 with `Product Review is Added`. |

Request shape:

```json
{
  "productId": 1,
  "rating": 5,
  "comment": "Works as expected"
}
```

The entity and DTO declare rating bounds of 1–5. The controller does not currently use `@Valid`, so request validation is not automatically applied at this route. Saving a review does not currently recalculate the product's aggregate rating or review count.

## 4. Data model

| Entity | Main fields and relationships |
| --- | --- |
| `Product` | Generated ID, name, price, description, category, seller, rating, review count, and stock. Has one-to-many image and review collections with cascade-all and orphan removal. |
| `ProductImage` | Generated ID, `publicId`, URL, and a product association. The constructor builds a public URL under `/uploads`. |
| `ProductRating` | Generated ID, optional comment, rating, and owning product association. |
| `Orders` | Generated ID, order lines, item total, tax, total amount, status, and reference ID. Order lines cascade with the order. |
| `OrderItem` | Generated ID, name, quantity, price, image, and product association. |

Hibernate creates/updates the schema based on entity mappings because both property files currently set `spring.jpa.hibernate.ddl-auto=update`. There are no versioned migration files in the inspected project. Naming and SQL types are left to Hibernate's defaults where the entity does not declare explicit table/column metadata.

## 5. Configuration

`application.properties` is the default configuration. It reads datasource values from environment/system properties:

```properties
DB_URL=jdbc:mysql://localhost:3306/emart
DB_USER=<database-user>
DB_PASS=<database-password>
```

The application entry point also reads a root-level `.env` file (if present) using `java-dotenv`. The property file uses placeholders, so provide all three datasource variables through the process environment, JVM system properties, or the `.env` loader. Do not commit real credentials.

`application-prod.properties` currently contains local MySQL connection settings with a root account and a literal password. It is not a safe production profile as checked in. Replace those values with externally supplied secrets before enabling the `prod` profile; never deploy with the checked-in credential. The `.gitignore` currently does not list `.env`, so verify that a local secrets file is excluded from version control before committing.

Other relevant settings:

| Setting | Current value/meaning |
| --- | --- |
| `server.port` | `8081` |
| `spring.web.resources.static-locations` | `file:uploads/` (relative to process working directory) |
| `spring.jpa.hibernate.ddl-auto` | `update` in both configurations |
| `spring.jpa.show-sql` | Enabled in the default configuration; disabled in `application-prod.properties` |

## 6. Run locally

Prerequisites: JDK 21, MySQL reachable by the application, and a database/schema named `emart` (or a JDBC URL targeting the desired schema). From the project root:

PowerShell:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/emart"
$env:DB_USER = "<database-user>"
$env:DB_PASS = "<database-password>"
.\mvnw.cmd spring-boot:run
```

The API should listen at `http://localhost:8081`. To build the executable archive:

```powershell
.\mvnw.cmd clean package
java -jar target\EMart-0.0.1-SNAPSHOT.jar
```

To select a Spring profile, pass it to the JVM, for example `java -Dspring.profiles.active=prod -jar target\EMart-0.0.1-SNAPSHOT.jar`. Ensure the selected profile's datasource settings are safe and externally managed first. The wrapper may download Maven components on first run.

The seed runner inserts ten sample products only if the product table is empty. Image records point into `uploads/products/`; keep that directory available to the process or replace local storage with a durable object store for multi-instance deployment.

## 7. Build and tests

The project includes a single `@SpringBootTest` context-load test. The POM also includes Spring Boot test dependencies. No unit, API contract, database migration, or end-to-end coverage was present in the inspected source. Run the current test suite with:

```powershell
.\mvnw.cmd test
```

This guide was produced from source inspection; the project was not built or run as part of documentation authoring.

## 8. Production readiness and operating notes

Before exposing this service beyond a trusted development environment, address the following observed implementation gaps:

1. **Authentication and authorization:** `EMartApplication` excludes Spring Security auto-configuration, and no application security configuration was found. The exposed catalog, order, and review routes therefore have no application-level authentication or authorization in the inspected code. Define identities, roles, and route policy before public deployment.
2. **Database secrets/profile:** Remove literal credentials from `application-prod.properties`, inject secrets through the deployment platform, rotate any credential that may have been used, and ensure `.env` is ignored and never committed.
3. **Schema changes:** Replace automatic `ddl-auto=update` in production with reviewed, versioned migrations and an explicit schema-validation policy. Back up the database before releases.
4. **Order integrity:** Derive price from trusted product records, validate quantities and request fields, handle an empty order, compute totals in a single consistent operation, use decimal monetary types, and make stock reservation/order creation transactional. Add payment integration and idempotency only when required by the product design.
5. **Validation and errors:** Apply Bean Validation with `@Valid` to request bodies and add a consistent exception-to-HTTP response layer. Return clear 400/404 responses for invalid input and missing product IDs.
6. **Uploads and static assets:** Local `uploads/` is tied to a single host and working directory. Use persistent storage or object storage, restrict upload types and sizes if upload support is added, and define cache/access policy for product media.
7. **Operations:** Add health/readiness checks, structured logs without secrets, metrics/alerting, graceful shutdown, and backup/restore procedures. No Actuator dependency, container/deployment manifest, or migration tool was present in the inspected tree.
8. **API robustness:** Validate pagination bounds, define stable sorting and API versioning, review search semantics and query performance, and add CORS policy if a browser frontend hosted on another origin will call the API.

These are implementation recommendations inferred from the current source and configuration; they are not features already supplied by the project.

## 9. Repository notes

The current project contains `pom.xml`, Maven Wrapper scripts, source and test trees, `uploads/`, and an existing `Documentation/Product Structure and database.md` file. Keep this guide aligned with any later changes to controllers, DTOs, profile properties, or schema migrations. The guide is stored separately at `D:\Chatgpt\EMart-Production-Documentation.md` because the linked Eclipse project resides outside the writable shared workspace.
