# Courier Tracking Service

A **Spring Boot 4 / Java 25** REST service that ingests streaming courier geolocations, accumulates each courier's **total travel distance** (Haversine), and logs when a courier **enters a store's perimeter** (100 m radius) — with a 1‑minute re‑entry de‑duplication window.

Built on **Clean Architecture + Hexagonal (Ports & Adapters) + DDD tactical patterns**, with a strict inward‑only dependency direction across three Maven modules.

**Presentation slides:** [From Chaos to Clarity: Hexagonal, Onion, Clean Architectures](https://speakerdeck.com/pelinsarihan/fromchaostoclarity-speakerdeck)

---

## Table of Contents

- [What it does](#what-it-does)
- [Domain model](#domain-model)
- [Architecture & patterns](#architecture--patterns)
- [The location‑update flow](#the-locationupdate-flow)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [REST API & curl walkthrough](#rest-api--curl-walkthrough)
- [Database schema](#database-schema)
- [Testing](#testing)
- [Project structure](#project-structure)
- [Configuration](#configuration)
- [Design notes & trade‑offs](#design-notes--trade-offs)

---

## What it does

The service consumes a stream of courier location readings and, for each courier, provides three capabilities:

1. **Total travel distance** — every new reading computes the great‑circle (Haversine) distance from the previous reading; the running total is queried on demand via `SUM(travel_distance)`.
2. **Store‑entry detection** — when a reading falls **within 100 m** of a store, an entry is logged. A **1‑minute re‑entry window** prevents duplicate entries while the courier lingers near a store.
3. **Store & courier management** — CRUD for stores and slim registration/lookup for couriers.

Five İstanbul store locations are seeded by Flyway (`V5__seed_stores`) from `stores.json` (e.g. *Atasehir Store*, *Novada Store*, …).

---

## Domain model

The domain is **vertically sliced per aggregate** and self‑validating (*always‑valid aggregates* — invariants enforced in constructors, violations throw `DomainException`).

| Aggregate / type | Slice | Responsibility |
|---|---|---|
| **`Courier`** (`AggregateRoot`) | `courier` | Slim identity — `CourierName` (first/last). Factory `register(name)`. |
| **`CourierLocation`** (`AggregateRoot`) | `tracking` | Append‑only geolocation reading. Computes the Haversine segment from the previous reading; rejects **future** and **out‑of‑order** timestamps; emits `CourierLocationRecordedEvent`. |
| **`Store`** (`AggregateRoot`) | `store` | Mutable `name` + `Location`. `isCourierInside(location)` uses `ENTRY_RADIUS_KM = 0.1`. |
| **`StoreEntry`** (`BaseEntity`) | `store` | A thin fact record `(courierId, storeId, entryTime)`. `isWithinReentryWindow(...)` enforces the 1‑minute rule. |
| **`StoreEntryDomainService`** (`@DomainService`) | `store` | Stateless rule that composes `Store` + `CourierLocation` to decide whether an entry should be logged. |

**Value objects** (immutable, self‑validating): `Location` (Haversine), `Distance`, `BoundingBox`, `CourierName`, and typed ids (`CourierId`, `StoreId`, …).
**Domain event**: `CourierLocationRecordedEvent` carries **primitives + ids only** (never an entity).

---

## Architecture & patterns

Three Maven modules with a **strict inward‑only** dependency direction — outer layers depend on inner, never the reverse:

```
   infrastructure  ──►  application  ──►  domain
   (adapters,           (use cases,       (aggregates, value objects,
    Spring, JPA,         ports,            domain services & events —
    controllers)         @Transactional)   pure Java, no Spring/Lombok)
```

Two lenses on the same code:

- **Clean Architecture** — concentric rings; the Dependency Rule holds strictly (every import points inward).
- **Hexagonal (Ports & Adapters)** — the application core is reached only through **inbound ports** (driving) and reaches the outside only through **outbound ports** (driven).

![Architecture — Hexagonal Ports & Adapters (left) and the Clean Architecture rings (right)](_docs/arhitectures.png)

**Patterns in use**

- **DDD tactical** — aggregate roots, entities, value objects, domain services, domain events, aggregate‑local event buffer (`pullDomainEvents()` drain‑and‑clear).
- **Ports & Adapters** — inbound/outbound ports as interfaces; adapters live only in `infrastructure`.
- **Strict persistence separation** — domain aggregates and JPA entities are **separate types** joined by hand‑written mappers.
- **Publish‑on‑save + Composite publisher** — the persistence adapter drains and publishes domain events after saving, via a `CompositeDomainEventPublisher` that fans out to a list of channels (today: an in‑process Spring `ApplicationEventPublisher` channel).
- **Marker‑annotation wiring** — `@DomainService` / `@ApplicationService` markers + `@ComponentScan` include‑filters keep Spring stereotypes out of `domain`/`application`.

---

## The location‑update flow

`POST /api/v1/courier-location/{courierId}` runs a **two‑transaction** flow linked by a synchronous `AFTER_COMMIT` event:

```
POST /courier-location/{id}
      │
      ▼  Tx-1  (courier reading)
CourierLocationApplicationService.recordLocation
  • load courier, compute Haversine segment vs. previous reading
  • reject future / non‑increasing recordedAt
  • save CourierLocation  ──►  publish CourierLocationRecordedEvent (on save)
      │
      ▼  AFTER_COMMIT, same thread (no @Async)
CourierLocationListener  ──►  StoreEntryApplicationService.logStoreEntry   [Tx-2, REQUIRES_NEW]
  • bounding‑box prefilter of nearby stores  (SQL)
  • precise 100 m radius check  +  1‑minute re‑entry check  (domain)
  • save StoreEntry (if any)
```

- **Two independent transactions** — a store‑entry failure never rolls back the durable courier reading.
- **At‑most‑once by design** — the listener swallows + logs store‑entry failures (no outbox); the source reading stays in `courier_locations` and is reconcilable later.
- The HTTP request **waits for Tx‑2** (synchronous `AFTER_COMMIT`, no `@EnableAsync`).

---

## Tech stack

| Area | Technology |
|---|---|
| Language / runtime | **Java 25**, **Spring Boot 4.0.5** |
| Web | `spring-boot-starter-web` (Spring MVC) |
| Persistence | Spring Data JPA / Hibernate, **PostgreSQL 16** |
| Migrations | **Flyway** (`V1`–`V5`, `ddl-auto=validate`) |
| API docs | springdoc‑openapi (Swagger UI at `/swagger-ui.html`) |
| Boilerplate | Lombok (**infrastructure only** — `domain`/`application` are hand‑written) |
| Testing | JUnit 5, AssertJ, **Testcontainers** (real Postgres) |
| Build / run | Maven (multi‑module), Docker + Docker Compose |

---

## Getting started

### Prerequisites

- Docker & Docker Compose (for the recommended path)
- For local builds: JDK 25 and Maven 3.9+

### Run everything with Docker (recommended)

Brings up Postgres **and** the app (the image builds an executable fat jar during its build stage):

```bash
docker compose up -d --build      # Postgres (health‑gated) + app on http://localhost:8080
docker compose logs -f app        # follow app logs
docker compose down -v            # stop and wipe the DB volume
```

### Run the app locally against a Compose Postgres

```bash
docker compose up -d postgres     # start Postgres only

# The spring-boot-maven-plugin is disabled in the root POM, so repackage explicitly:
mvn clean install -DskipTests \
  && mvn -pl infrastructure package spring-boot:repackage -DskipTests \
  && java -jar infrastructure/target/infrastructure-1.0.0.jar
```

- App: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

> **Base images:** the Dockerfile uses **Eclipse Temurin 25** (`maven:3.9-eclipse-temurin-25` to build, `eclipse-temurin:25-jre` to run) — the Docker Hub `openjdk` image is deprecated and publishes no Java 25 GA tag.

---

## REST API & curl walkthrough

| Method | Path | Body | Result |
|---|---|---|---|
| `POST` | `/api/v1/couriers` | `{firstName, lastName}` | `200` `CourierResponse` |
| `GET` | `/api/v1/couriers/{courierId}` | – | `200` `CourierResponse` |
| `POST` | `/api/v1/stores` | `{name, latitude, longitude}` | `200` `StoreResponse` |
| `GET` | `/api/v1/stores` | – | `200` `[StoreResponse]` |
| `GET` | `/api/v1/stores/{storeId}` | – | `200` `StoreResponse` |
| `PUT` | `/api/v1/stores/{storeId}` | `{name, latitude, longitude}` | `200` `StoreResponse` |
| `DELETE` | `/api/v1/stores/{storeId}` | – | `204` |
| `POST` | `/api/v1/courier-location/{courierId}` | `{latitude, longitude, recordedAt}` | `204` (runs store‑entry detection) |
| `GET` | `/api/v1/courier-location/{courierId}/distance` | – | `200` `{courierId, distanceKm}` |

> `recordedAt` is **epoch milliseconds** (a `Long`); it must be **strictly increasing** per courier and **not in the future**.

### End‑to‑end scenario

```bash
BASE=http://localhost:8080

# 1) List the seeded stores (5 rows from Flyway V5)
curl -s "$BASE/api/v1/stores" | jq

# 2) Register a courier and capture its id
COURIER_ID=$(curl -s -X POST "$BASE/api/v1/couriers" \
  -H 'Content-Type: application/json' \
  -d '{"firstName":"Courier","lastName":"One"}' | jq -r '.id')
echo "courier: $COURIER_ID"

# 3) Send a reading INSIDE "Atasehir Store" (40.9923307, 29.1244229)
#    → 204, and a store entry is logged synchronously (AFTER_COMMIT)
curl -i -X POST "$BASE/api/v1/courier-location/$COURIER_ID" \
  -H 'Content-Type: application/json' \
  -d '{"latitude":40.9923307,"longitude":29.1244229,"recordedAt":1735725600000}'

# 4) Send a later reading elsewhere (accumulates travel distance)
curl -i -X POST "$BASE/api/v1/courier-location/$COURIER_ID" \
  -H 'Content-Type: application/json' \
  -d '{"latitude":41.0066851,"longitude":28.6552262,"recordedAt":1735725660000}'

# 5) Query the total travel distance
curl -s "$BASE/api/v1/courier-location/$COURIER_ID/distance" | jq
# → {"courierId":"<uuid>","distanceKm":39.4...}
```

### Store CRUD

```bash
# Create
STORE_ID=$(curl -s -X POST "$BASE/api/v1/stores" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Kadikoy Store","latitude":40.99,"longitude":29.02}' | jq -r '.storeId')

curl -s   "$BASE/api/v1/stores/$STORE_ID" | jq                      # read
curl -s -X PUT "$BASE/api/v1/stores/$STORE_ID" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Kadikoy Store (moved)","latitude":40.98,"longitude":29.03}' | jq   # update
curl -i -X DELETE "$BASE/api/v1/stores/$STORE_ID"                  # delete → 204
```

### Error shape

All errors return `{"code": <int>, "message": <string>, "timestamp": <epochMillis>}` — e.g. validation failures → `400 code 4000`, a duplicate `(courier_id, recorded_at)` → `409 code 4090`, a future/out‑of‑order timestamp → `400 code 1106 / 1107`.

---

## Database schema

Schema is owned by **Flyway** (`ddl-auto=validate`). Ids are **app‑assigned UUIDs** (except `store_entry_logs.id`, a `BIGSERIAL`). Relationships below are **logical only** — there are no FK constraints.

![Database schema — couriers, stores, courier_locations, store_entry_logs (relationships are logical; no FK constraints)](_docs/db-diagram.png)

| Table | Key columns | Notes |
|---|---|---|
| `stores` | `id` (UUID) | Index `(latitude, longitude)` for the bounding‑box prefilter. Seeded with 5 rows. |
| `couriers` | `id` (UUID) | Slim: `first_name`, `last_name`. |
| `courier_locations` | `id` (UUID) | `travel_distance` = Haversine segment. `UNIQUE (courier_id, recorded_at)` guards duplicate readings; index serves "latest reading" + `SUM`. |
| `store_entry_logs` | `id` (BIGSERIAL) | One row per logged store entry; index on `(courier_id, store_id, entry_time)`. |

---

## Testing

**106 tests**, one style per module:

| Module | Style | Count | How |
|---|---|---|---|
| `domain` | Pure unit (JUnit 5 + AssertJ, no Spring/mocks) | 74 | value objects, aggregates, domain service |
| `application` | Fake‑based (in‑memory port implementations) | 18 | use‑case services against `application.support.*` fakes |
| `infrastructure` | Integration (`@SpringBootTest` + MockMvc + **Testcontainers** Postgres) | 14 | full REST + persistence + the AFTER_COMMIT flow |

Test method naming: `MethodName_Should_ExpectedBehavior_When_StateUnderTest`; bodies follow **given / when / then**.

```bash
mvn test                          # all 106 tests (infrastructure needs Docker for Testcontainers)
mvn test -pl domain,application   # fast subset, no Docker
mvn test -pl infrastructure       # integration tests only (needs Docker)
```

---

## Project structure

```
courier-tracking-service/
├── domain/            # pure Java — aggregates, value objects, domain services & events (no Spring, no Lombok)
├── application/       # use cases, inbound/outbound ports, @Transactional only
├── infrastructure/    # Spring Boot app — controllers, JPA adapters, event publishers, Flyway, config
├── Dockerfile         # multi‑stage build → executable fat jar (Temurin 25)
├── docker-compose.yaml# Postgres + app
└── CLAUDE.md          # detailed engineering notes
```

---

## Configuration

Datasource is env‑overridable (defaults target the Compose Postgres):

| Variable | Default |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/courier_tracking` |
| `SPRING_DATASOURCE_USERNAME` | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` |
| Server port | `8080` |

---

## Design notes & trade‑offs

- **The domain never reads the clock** — the application injects `now` into `CourierLocation.recordLocation(...)`, keeping the domain deterministic and testable.
- **Events carry primitives + ids only** — never an aggregate or session‑bound entity.
- **Two‑transaction split** protects the primary courier write from store‑entry failures (`REQUIRES_NEW`), accepting **at‑most‑once** store‑entry detection (no outbox).
- **Synchronous `AFTER_COMMIT`** — the HTTP call waits for store‑entry detection; add `@EnableAsync` + `@Async` to make it fire‑and‑forget.
- **`mvn spring-boot:run` is disabled** — the plugin is commented out in the root POM; the Docker build and the local run above invoke `spring-boot:repackage` explicitly.
