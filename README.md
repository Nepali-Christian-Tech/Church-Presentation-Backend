# Church Presentation Backend

Spring Boot REST API that serves the Nepali Bible and Nepali hymns ("bhajan") to the
Church Presentation Angular frontend, which projects songs and scripture during services.

- Java 25, Spring Boot 4.2, Gradle wrapper
- PostgreSQL, schema and seed data managed by Liquibase (`src/main/resources/changelog/app_master.xml`)
- Redis cache (optional at runtime, see [Caching](#caching))
- OpenAPI docs via springdoc: `/swagger-ui.html` and `/v3/api-docs`

## API

All responses are JSON. Errors always look like
`{"status": 404, "error": "Not Found", "message": "Song 12 not found"}`.

### Songs

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/songs` | - | All songs **with lyrics** `[{id, songCode, title, url, lyrics}]` (large, about 3 MB; kept for compatibility) |
| GET | `/api/songs/summary` | - | All songs without lyrics `[{id, songCode, title}]` |
| GET | `/api/songs/{id}` | - | One song `{id, songCode, title, url, lyrics}`; 404 if missing or deleted |
| GET | `/api/songs/search?q=` | - | Case-insensitive match on title, song code or lyrics, returns summaries `[{id, songCode, title}]` |
| GET | `/api/songs/search?title=` | - | Legacy: case-insensitive title match, returns full songs |
| GET | `/api/songs/search/advanced?title=&songCode=&lyrics=` | - | All given filters must match (case-insensitive), returns full songs |
| POST | `/api/songs` | admin | Create. Body `{songCode?, title, url?, lyrics}`; `title` and `lyrics` required. Returns 201 + song |
| PUT | `/api/songs/{id}` | admin | Replace a song's fields (same body as POST). Returns the song |
| DELETE | `/api/songs/{id}` | admin | Soft delete (sets `deleted_at`). Returns 204 |

Soft-deleted songs are excluded from every read endpoint.

### Bible

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/bible/book-info` | - | `[{bookId, testament, bookNepali, bookEnglish, bookShort, chapter}]`; `chapter` is the number of stored chapters **including chapter 0** |
| GET | `/api/bible/{book}/{chapter}` | - | `[{id, book, chapter, verse, scripture, testament, bookShort, bookNepali, bookEnglish, version, isTitle}]`; `scripture` is HTML, `isTitle = 1` rows are section headings for the verse that follows, chapter `0` is the book introduction. Rows are returned in reading order |
| GET | `/api/bible/verses/{book}/{chapter}` | - | Compact `[{verseNumber, verseText}]` |
| POST | `/api/bible/upload` | admin | Not implemented yet, returns 501 |

An unknown book/chapter returns an empty list.

### Authentication for write endpoints

All `POST`, `PUT`, `PATCH` and `DELETE` requests under `/api/**` need the header

```
X-Admin-Key: <value of ADMIN_API_KEY>
```

- header missing or wrong: `401`
- `ADMIN_API_KEY` not set on the server: writes are disabled, every write returns `403`

`GET` requests are public.

## Configuration

Everything is configured with environment variables (see `.env.example`).

| Variable | Default | Purpose |
|----------|---------|---------|
| `SPRING_DATASOURCE_HOST` | `localhost` | Postgres host |
| `SPRING_DATASOURCE_PORT` | `5432` | Postgres port |
| `SPRING_DATASOURCE_DBNAME` | `presentation` | Database name |
| `SPRING_DATASOURCE_USERNAME` | (required) | Database user |
| `SPRING_DATASOURCE_PASSWORD` | (required) | Database password |
| `REDIS_HOST` | `localhost` | Redis host |
| `REDIS_PORT` | `6379` | Redis port |
| `REDIS_TIMEOUT` | `2s` | Redis connect/command timeout |
| `CACHE_TYPE` | `redis` | `redis`, `simple` (in-memory) or `none` |
| `CACHE_TTL` | `1h` | Cache entry lifetime |
| `ADMIN_API_KEY` | empty (writes disabled) | Shared secret for write endpoints. Generate with `openssl rand -hex 32` |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Comma-separated origins allowed to call `/api/**` from a browser. Patterns such as `https://*.example.org` work |
| `SHOW_SQL` | `false` | Log SQL statements |

### Caching

Song lists, single songs, searches, book info and Bible chapters are cached in Redis for
`CACHE_TTL`. Any song write clears the song caches. If Redis is unreachable the app still
starts and serves requests from the database (cache errors are logged as warnings), but each
request then waits for the Redis timeout (`REDIS_TIMEOUT`, once for the read and once for the write, about 4 s with the default). To run without Redis at all, set `CACHE_TYPE=simple`
or `CACHE_TYPE=none`.

## Running

### Docker Compose (app + Postgres + Redis)

```bash
cp .env.example .env      # then set POSTGRES_PASSWORD, ADMIN_API_KEY, CORS_ALLOWED_ORIGINS
docker compose up --build
```

The API is on `http://localhost:8080` (`APP_PORT`). On the first start Liquibase loads the
Bible and song seed data (about 16 MB of SQL), which takes a minute or two. Postgres data is
kept in the `postgres-data` volume; `docker compose down -v` removes it.

The defaults in `docker-compose.yml` are for local development only.

### Locally with Gradle

Requires JDK 25 and a running Postgres (and optionally Redis):

```bash
export SPRING_DATASOURCE_USERNAME=user SPRING_DATASOURCE_PASSWORD=password SPRING_DATASOURCE_DBNAME=church_db
./gradlew bootRun
```

## Tests

The tests need no database or Redis (controller slice tests with mocked services and plain
unit tests):

```bash
./gradlew test
```

Without a local JDK 25:

```bash
docker run --rm -v "$PWD":/app -w /app eclipse-temurin:25-jdk ./gradlew test --no-daemon
```

## CI/CD

- `.github/workflows/ci.yml` runs the tests and builds the jar on every push and pull request.
- `.github/workflows/docker-image.yml` runs the tests, then builds and pushes
  `nepalichristiantech/church-presentation-backend` to Docker Hub on pushes to `main` and calls
  the deploy webhook.

## Database changes

Never edit an existing Liquibase changeset; add a new one to `app_master.xml`.
