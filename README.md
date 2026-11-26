# COM619-Assessment

## Authentication

The browser auth flow, endpoint reference, sample `fetch` calls, cookie/CSRF behavior, and deployment settings are documented in [AUTHENTICATION.md](./AUTHENTICATION.md).

## Database identifiers

The `recipe.users` table now has an auto-incrementing integer `id` primary key and a generated, unique `uuid`. The Liquibase migration retains existing user UUID values while renaming the old UUID primary-key column. This repository currently defines only the `Users` entity; recipe/profile entities maintained in another project need the same mapping and migration in the service that owns those tables.