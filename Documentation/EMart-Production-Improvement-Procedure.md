# EMart Production Improvement Procedure

This procedure turns the current EMart Spring Boot project into a safer, testable service in small reviewable stages. Follow the stages in order. Keep each stage in its own change/commit, run the listed checks, and do not deploy until the release gates pass.

## Can the project guide be added?

Yes. The project already contains a `Documentation` folder. Keep the project guide and this procedure there so they are versioned with the source. The guide explains what the current code does; this procedure describes work to do. Update both whenever implementation or configuration changes.

## Current baseline

The inspected code currently has product list/detail/search routes, review creation, order creation/lookup, a MySQL/JPA persistence layer, a seed runner, and local file-backed product images. The main production issues to resolve are:

- `application-prod.properties` has local root database credentials, including a literal password.
- The application excludes Spring Security auto-configuration, and no replacement route security policy was found.
- JPA uses `ddl-auto=update`; no migration scripts were found.
- Order prices and quantities are accepted from the client; stock is not reserved or decremented.
- Request validation is not activated on controller request bodies; missing-product failures are inconsistent.
- Uploads use a relative local directory, which is not durable across machines or instances.
- There is only a Spring context-load test; no project deployment/health configuration was found.

Confirm each point against the current branch before changing it. The code may have changed since this baseline was written.

## Stage 0 — Establish a safe working baseline

1. Create a feature branch and record the current commit.
2. Review `.gitignore` and ensure `.env`, local secret files, logs, and generated uploads are not committed. Check the Git index/history for credentials before publishing a repository; deleting a secret from the latest file does not remove it from history.
3. If any real credential was committed or shared, rotate it with the database/provider owner and update the deployment secret store.
4. Record how to build and run the current project; capture current API behavior for list/search, product detail, order creation/lookup, and review creation.
5. Add tests before changing business behavior so regressions are visible.

**Complete when:** the branch is clean, secrets are outside source control, current behavior is captured, and the existing build/test commands have a recorded result.

## Stage 1 — Fix configuration and secret handling

1. Remove the literal username/password from `src/main/resources/application-prod.properties`. Keep only non-secret defaults there, or reference environment variables such as `${DB_URL}`, `${DB_USER}`, and `${DB_PASS}`.
2. Remove `.env` from any tracked files and add it to `.gitignore`. Commit a `.env.example` containing variable names and safe placeholders only.
3. Keep database credentials in the deployment platform's secret manager or protected environment configuration. Never place real credentials in Markdown, source, CI logs, shell history, or screenshots.
4. Choose one documented configuration mechanism. The code currently reads `.env` explicitly and Spring also reads environment/system properties; document precedence and avoid silently relying on a developer's working directory.
5. Make `prod` profile activation explicit in the deployment command/configuration. Verify the effective profile and datasource without printing the password.

**Complete when:** no usable credential is stored in the repository, the production app starts using externally supplied configuration, and missing required variables fail clearly at startup.

## Stage 2 — Add authentication and authorization

1. Decide who calls the API (storefront, admin, service-to-service) and which operations are public. Product browsing may be public; order lookup and review creation should not be assumed public.
2. Replace the security auto-configuration exclusions in `EMartApplication.java` with an explicit Spring Security configuration. Use a supported identity provider or a well-maintained token-based setup; do not build password/token cryptography from scratch.
3. Require authentication for private routes and enforce ownership/role checks for order access and administrative actions. A random reference ID is not a substitute for authorization.
4. Configure CORS for only the real frontend origins if browser clients require cross-origin access. Keep CSRF policy appropriate to the chosen authentication method.
5. Add tests proving anonymous access is denied where required, permitted access succeeds, and one user's token cannot read another user's order.

**Complete when:** every route has a written access policy and automated tests enforce it.

## Stage 3 — Make API inputs and errors predictable

1. Add Jakarta Bean Validation constraints to request DTOs: required product IDs, non-empty order lines, positive quantities, and valid rating range. Use `BigDecimal` for monetary values instead of `Double`.
2. Add `@Valid` to the request body parameters in `OrderController` and `ProductReviewController`. Validate pagination (`page >= 0`, `size` within a documented maximum) and price range (`minPrice <= maxPrice`).
3. Replace generic `RuntimeException` failures with specific not-found/invalid-request exceptions.
4. Add a `@RestControllerAdvice` that returns one stable error shape, for example `timestamp`, `status`, `code`, `message`, and `path`. Do not expose stack traces or SQL details to clients.
5. Define response DTOs for product detail, review, and order lookup instead of returning persistence entities directly. This prevents accidental serialization of relationships and makes the API contract deliberate.
6. Add API contract examples and status codes to the project guide (including validation errors and 404 behavior).

**Complete when:** malformed input receives a consistent 400, missing resources receive a consistent 404, and response JSON contains only intended fields.

## Stage 4 — Make order processing financially and transactionally sound

1. Treat the request as product IDs and quantities. Load current product records on the server and calculate prices from trusted records; do not trust the submitted name, image, or price for charging or order totals.
2. Use `BigDecimal` with an explicit currency and rounding policy. Document whether tax is a fixed amount or a percentage and how it is calculated. Do not keep a magic `10.0` tax value without a clear business rule.
3. Validate all products and stock before saving. Define behavior for discontinued, unavailable, or insufficient-stock products.
4. Mark order creation and stock changes as a transaction. Use concurrency-safe stock updates/locking so simultaneous requests cannot oversell inventory.
5. Generate one reference ID per order, independent of the number of lines. Reject empty orders. Add idempotency if clients may safely retry a timed-out create request.
6. Keep order status transitions explicit. Do not report an order as paid until a payment provider confirms it. If payments are introduced, use provider webhooks and verify their signatures.
7. Add tests for stale prices, invalid IDs, empty line lists, zero/negative quantities, duplicate retries, stock races, rollback, and correct totals.

**Complete when:** totals are derived from trusted data, order and inventory changes commit or roll back together, and race/retry behavior is specified and tested.

## Stage 5 — Define the product/review data behavior

1. Decide whether product `rating` and `numOfReview` are maintained values or derived values. Recalculate/update them consistently when a review is created, edited, or removed.
2. Validate review payloads at the controller boundary and decide whether duplicate reviews are allowed and whether a reviewer identity is required.
3. Make keyword search case-insensitive consistently (the current code lowercases the keyword but not the stored field) and escape wildcard characters if literal matching is intended.
4. Add indexes based on measured query patterns, especially for common category, price, and relationship lookups. Use pagination for search results before catalog growth makes unbounded responses costly.
5. Define stable sorting for product pages and make category/rating semantics explicit in the API documentation.

**Complete when:** review aggregates and search behavior match the documented contract and are covered by repository/service tests.

## Stage 6 — Introduce controlled database migrations

1. Select a migration tool supported by the team's deployment process, such as Flyway or Liquibase.
2. Create an initial migration that matches the current production schema. Review it against a real schema snapshot; do not assume Hibernate's inferred table/column names without checking.
3. Run migrations in CI against an empty database and an upgrade copy of the current schema.
4. Change the production Hibernate setting from `ddl-auto=update` to a non-mutating validation mode after migrations are in place. Keep development behavior separate from production behavior.
5. Define backup, restore, migration ordering, and rollback/forward-fix procedures. Test restoration, not just backup creation.

**Complete when:** a clean database can be created and an existing database can be upgraded reproducibly without Hibernate making unreviewed schema changes.

## Stage 7 — Make image/file storage durable

1. Decide whether image files are bundled static assets or uploaded at runtime. The current source has local `uploads/` and a file-system static resource mapping; it does not show a complete upload API.
2. For runtime-managed product images, use durable shared object storage or a persistent volume with backups. Avoid host-local storage for horizontally scaled instances.
3. Store stable object keys/URLs, not machine-specific absolute paths. Define CDN/cache behavior and deletion/retention policy.
4. If upload endpoints are added, enforce size/type limits, inspect content rather than trusting the filename/MIME header, generate server-side names, and prevent path traversal.
5. Test application behavior when media is missing or storage is unavailable.

**Complete when:** image availability survives restarts and deployments, and any upload path has documented limits and security controls.

## Stage 8 — Add production operations and deployment controls

1. Add health/readiness endpoints using an approved health-check mechanism. Keep readiness tied to required dependencies without leaking configuration.
2. Emit structured logs with request/correlation IDs. Never log passwords, tokens, full payment data, or unnecessary personal data.
3. Add metrics for request count/latency/error rate, database pool health, order failures, and inventory conflicts. Set actionable alerts and an owner for each.
4. Set explicit connection-pool, HTTP timeout, graceful-shutdown, memory, and request-size limits appropriate to the chosen host.
5. Configure TLS at the edge, restrict database network access, use least-privilege database credentials, and keep production secrets out of build artifacts.
6. Add a repeatable deployment definition (container/VM/platform pipeline), immutable artifact versioning, and a rollback procedure. No deployment manifest was present in the inspected baseline.
7. Decide whether demo product seeding should run in production. If it is development-only, gate it by profile or move it into explicit fixture tooling.

**Complete when:** operators can determine whether the service is healthy, diagnose failures without secret leakage, deploy a known artifact, and roll back safely.

## Stage 9 — Verify before release

Run the checks required by the release pipeline. Do not treat a successful compile alone as production approval.

1. `./mvnw clean verify` (Windows: `mvnw.cmd clean verify`).
2. Unit tests for services/specifications and controller/API tests for routes, validation, auth, and error responses.
3. Integration tests against the supported MySQL version, including migration from both empty and existing schemas.
4. Dependency and static analysis scans; resolve or document accepted findings.
5. Smoke tests in a production-like environment using non-production data and secret values.
6. Load test expected catalog/search/order traffic; verify database connections, query plans, and latency targets.
7. Backup/restore and deployment rollback rehearsal.
8. Manual release review of profile activation, secret injection, route access, migration plan, monitoring, and rollback owner.

**Release gate:** do not expose the service publicly until authentication policy, secret handling, order integrity, schema migration, and operational recovery have all passed their applicable checks.

## Suggested change order

```text
Safe baseline
   → secrets/configuration
   → API validation and response contract
   → authentication/authorization
   → order and inventory correctness
   → migrations and durable storage
   → monitoring/deployment
   → release verification
```

Security and payment requirements may change the order of implementation details, but resolve credentials and define route access before public deployment.

## Documentation maintenance

After each stage, update `EMart-Project-Guide.md` with the implemented behavior, configuration names, endpoint contract, migration process, and operating steps. Keep this procedure's baseline section current; strike completed tasks only after the corresponding acceptance criteria pass. Never include secrets or real customer data in either document.
