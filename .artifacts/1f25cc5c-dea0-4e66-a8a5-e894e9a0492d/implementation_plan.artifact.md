# Implementation Plan - Expand CRUD Operations

The application currently has basic CRUD for `City` (JDBC) and `ExposedUser` (Exposed R2DBC). I will expand these with "List All" capabilities and add a new `Product` entity to further demonstrate CRUD patterns.

## User Review Required

> [!NOTE]
> I will be adding `GET /cities` and `GET /users` to list all records.
> I will also add a new `Product` entity with full CRUD at `/products`.

## Proposed Changes

### City CRUD Expansion

#### [MODIFY] [CitySchema.kt](file:///Users/apple/Downloads/production/src/main/kotlin/CitySchema.kt)
- Add `readAll()` method to `CityService`.

#### [MODIFY] [Postgres.kt](file:///Users/apple/Downloads/production/src/main/kotlin/Postgres.kt)
- Add `get("/cities")` route.

### User CRUD Expansion

#### [MODIFY] [UsersService.kt](file:///Users/apple/Downloads/production/src/main/kotlin/UsersService.kt)
- Add `readAll()` method to `ExposedUserService`.

#### [MODIFY] [Exposed.kt](file:///Users/apple/Downloads/production/src/main/kotlin/Exposed.kt)
- Add `get("/users")` route.

### New Product Entity [NEW]

#### [NEW] [ProductSchema.kt](file:///Users/apple/Downloads/production/src/main/kotlin/ProductSchema.kt)
- Define `Product` data class and `ProductService` using JDBC.

#### [MODIFY] [application.yaml](file:///Users/apple/Downloads/production/src/main/resources/application.yaml)
- Register a new module for Products.

#### [NEW] [Products.kt](file:///Users/apple/Downloads/production/src/main/kotlin/Products.kt)
- Define Ktor module and routes for `/products`.

## Verification Plan

### Automated Tests
- Run `./gradlew run` and use `curl` or a browser to verify:
  - `GET /cities`
  - `GET /users`
  - `POST /products` then `GET /products`
