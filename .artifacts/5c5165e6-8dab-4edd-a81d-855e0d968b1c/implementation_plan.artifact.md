# Connect to Supabase PostgreSQL Database

The user wants to connect the application to a Supabase PostgreSQL database using the provided connection string.

## User Review Required

> [!IMPORTANT]
> I will configure the application to use the Supabase database. Please ensure the password `y8yUaAyKb6Orwfg9` is kept secure and not committed to public repositories in a real production environment.

## Proposed Changes

### Configuration

#### [MODIFY] [application.yaml](file:///Users/apple/Downloads/production/src/main/resources/application.yaml)
Add the `postgres` configuration block with the Supabase connection details.

### Database Connection Logic

#### [MODIFY] [Postgres.kt](file:///Users/apple/Downloads/production/src/main/kotlin/Postgres.kt)
Change the `configurePostgres` function to use the external Supabase connection instead of the embedded H2 database.

#### [MODIFY] [Exposed.kt](file:///Users/apple/Downloads/production/src/main/kotlin/Exposed.kt)
Update the `configureExposed` function to connect to the Supabase database. Since it currently uses R2DBC with H2, I will update it to use JDBC with PostgreSQL for simplicity, or keep R2DBC if I can find/add the dependency. Given the current project setup, switching to standard Exposed JDBC connection for Supabase might be more robust.

## Verification Plan

### Manual Verification
- Deploy the application and check the logs to ensure it successfully connects to the Supabase instance.
- Try to hit the `/cities` or `/users` endpoints to verify database operations.
