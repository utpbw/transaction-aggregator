# Transaction Aggregator

A Spring Boot REST service that aggregates financial transaction data from two remote data servers. It accepts an account number, fetches matching transactions from both servers in parallel with automatic retry on transient errors, merges and sorts the results by timestamp (newest first), and returns a combined JSON list. Fetched data is cached in-memory so repeated requests for the same account are served instantly without re-querying the slow remote servers.

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 23 |
| Framework | Spring Boot 3.x |
| Build tool | Gradle 8.x |
| HTTP client | Spring `RestTemplate` |
| Async | `CompletableFuture` |
| Cache | Spring Cache (ConcurrentMapCacheManager) |
| Test framework | Hyperskill `hs-test` + JUnit 4 |

## How to Run

```bash
./gradlew :Transaction_Aggregator-task:bootRun
```

The service starts on **http://localhost:8080**.

The two remote data servers must be running on `http://localhost:8888` and `http://localhost:8889`.

## API Reference

| Method | URL | Auth | Description |
|---|---|---|---|
| GET | `/aggregate?account={account}` | None | Fetch merged, sorted transactions for the given account from both servers |

## Request / Response Examples

**Request:**
```
GET /aggregate?account=02248
```

**Response `200 OK`:**
```json
[
  {
    "id": "31969aef-ffbe-413a-8a94-bc920556a0d4",
    "serverId": "server-04",
    "account": "02248",
    "amount": "5120",
    "timestamp": "2023-12-24T00:02:31.886783206"
  },
  {
    "id": "dcc57df0-d815-497f-be1d-b3fb419b9bee",
    "serverId": "server-04",
    "account": "02248",
    "amount": "4933",
    "timestamp": "2023-12-21T10:33:56.886823126"
  },
  {
    "id": "398c135b-b055-4415-a7be-4beb4a3c7da8",
    "serverId": "server-25",
    "account": "02248",
    "amount": "1205",
    "timestamp": "2023-12-19T16:56:48.886729416"
  }
]
```

If neither server has transactions for the requested account, an empty JSON array `[]` is returned with status `200 OK`.

## Transaction Fields

| Field | Type | Description |
|---|---|---|
| `id` | string | Unique transaction UUID |
| `serverId` | string | Identifier of the server that owns the transaction |
| `account` | string | Account number the transaction belongs to |
| `amount` | string | Transaction amount |
| `timestamp` | string | ISO-8601 local datetime, used for descending sort |

## Behaviour / Validation Rules

| Rule | Detail |
|---|---|
| `account` parameter | Required query parameter; forwarded verbatim to both remote servers |
| Retry on error | Up to 5 attempts per server on HTTP 503 or 529; other errors propagate immediately |
| Parallel fetch | Both servers are queried concurrently via `CompletableFuture` |
| Caching | Combined result per account is cached in-memory for the lifetime of the process |
| Sort order | Transactions sorted by `timestamp` descending (newest first) |

## How to Run the Tests

```bash
./gradlew :Transaction_Aggregator-task:test
```

The test suite starts mock HTTP servers on ports 8888 and 8889, exercises the `/aggregate` endpoint, and verifies correct merging, sorting, retry behaviour, and response time (must be < 4 s per request).
