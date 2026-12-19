# Product Search — CodeWalnut Java Full Stack Exercise

A small product search application: a Spring Boot API and a React search
page. Scope is search only, as instructed — no login, no admin features,
no deployment setup.

## Layout

```
backend/    Spring Boot 3.3 / Java 21 API (Maven, H2 embedded database)
frontend/   React 18 + Vite search page
```

## How to run

You need JDK 21 and Node 18+.

**1. Backend** (http://localhost:8080):

```bash
cd backend
./mvnw spring-boot:run
```

The embedded H2 database is created and seeded automatically on every
start (see `backend/src/main/resources/data.sql`), so there is nothing
to install or configure.

**2. Frontend** (http://localhost:5173), in a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Vite proxies `/api` calls to the backend on port 8080, so open
http://localhost:5173 and start searching. Try `alpha`, `A+B`, `.*`,
and the category filter.

## API

```
GET /api/products/search?q=&category=&page=0&size=20
```

| Parameter  | Default | Rules |
|------------|---------|-------|
| `q`        | `""`    | Trimmed, lowercased, matched as a **literal prefix** of the product name. Max 80 characters. Blank matches all active products. |
| `category` | `""`    | Empty = all categories. Otherwise exactly `TOOLS`, `OFFICE` or `ELECTRONICS` (case-sensitive). |
| `page`     | `0`     | Whole number, 0–1000. |
| `size`     | `20`    | Whole number, 1–100. |

Response:

```json
{
  "items": [{ "id": "FIX-001", "name": "Alpha Drill", "category": "TOOLS", "priceCents": 10000 }],
  "page": 0,
  "size": 20,
  "total": 3,
  "totalPages": 1
}
```

`total` is the exact count before pagination; `totalPages` is
`ceil(total / size)` and `0` when there are no results. A valid page
beyond the results returns empty `items` with the same `total`.
Invalid input (bad category, out-of-range or non-numeric page/size,
over-long `q`) returns **400** with an `error` message — never a 500.

## Tests

```bash
cd backend
./mvnw test
```

Integration tests (`ProductSearchControllerTest`) run against the seeded
fixtures FIX-001…FIX-007 and cover: case-insensitive trimmed prefix
matching, literal handling of `A+B` and `.*`, inactive products never
appearing, query + category combined, exact pagination totals
(including a page beyond the results), and 400 responses for invalid
category, page, size and query length.

## Design decisions

- **Literal prefix, never regex.** User input is never turned into a
  regular expression. The query is trimmed and lowercased, SQL `LIKE`
  wildcards (`%`, `_`, `\`) in it are escaped, and the database matches
  `name_key LIKE '<escaped-prefix>%' ESCAPE '\'`. So `A+B` finds only
  "A+B Adapter" and `.*` finds nothing.
- **`name_key` column.** Each product stores a lowercase copy of its
  name. Searching and sorting use it, which makes matching
  case-insensitive and ordering stable: `name_key` ascending, then `id`
  ascending (so two "Alpha Drill" rows always come out in id order).
- **Pagination in the query.** Filtering, sorting and paging all happen
  in the database via Spring Data `Pageable`; the API never loads every
  product and filters in Java. The frontend likewise only ever asks for
  one page at a time.
- **Validation in one place.** Parameters are read as text and validated
  in `SearchService`, so non-numeric values like `page=abc` get the same
  clean 400 as out-of-range values instead of a framework error.
- **Frontend behaviour.** Typing is debounced (~300 ms), changing the
  query/category/page size resets to page 0, and in-flight requests are
  cancelled with `AbortController` so a slow earlier response cannot
  overwrite a newer one. Loading, empty and error states are shown
  explicitly; prices are formatted as USD from `priceCents`.

## AI tools note

I used AI tools to help plan the approach, draft the code and review it
against the requirements. I verified the result by running the backend
test suite and checking the key search cases manually (`alpha` in TOOLS,
`A+B`, `.*`, pagination totals, and the 400 cases).
