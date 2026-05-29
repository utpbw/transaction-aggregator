# Changelog

All notable changes to this project are documented here.

## Stage 4 — Long Queries (2026-05-29)

### Added
- `@EnableCaching` + `@Cacheable("transactions")` on `/aggregate` so each account's merged result is cached in-memory after the first fetch; subsequent requests for the same account return instantly.
- Parallel `CompletableFuture`-based fetching: both data servers are queried concurrently, halving the effective wait time compared to sequential requests.

### Changed
- `build.gradle`: added `spring-boot-starter-cache` dependency.

---

## Stage 3 — Faulty Servers (2026-05-29)

### Added
- `fetchWithRetry()` helper that retries a data-server request up to 5 times when the server responds with HTTP 503 (Service Unavailable) or 529 (Too Many Requests); other error codes propagate immediately.

---

## Stage 2 — Fetch Data (2026-05-29)

### Added
- `Transaction` model class with fields `id`, `serverId`, `account`, `amount`, `timestamp`.
- `/aggregate?account={account}` endpoint fetches transactions from both `http://localhost:8888` and `http://localhost:8889`, merges the two lists, sorts by `timestamp` descending, and returns the combined JSON array.

### Changed
- `/aggregate` endpoint parameter changed from a ping relay to account-based transaction lookup.

---

## Stage 1 — Send a Ping (2026-05-29)

### Added
- Initial Spring Boot project scaffolding.
- `GET /aggregate` endpoint that forwards a request to `http://localhost:8889/ping` and returns the plain-text response to the caller.
- `application.properties` with baseline JPA and Jackson settings.
