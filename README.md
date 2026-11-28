# auth-service

A small authentication and authorization service built with Spring Boot. Users log in with a username and password, get a signed JWT back, and use it to call protected endpoints. Access is controlled through roles and permissions stored in PostgreSQL.

I built it to get hands-on with Spring Security and JWT beyond tutorials, and to make my own decisions about how the pieces fit together.

## Stack

- Java 21, Spring Boot 4.2.0
- Spring Security, Spring Data JPA
- PostgreSQL 16 (via Docker Compose)
- JWT with [jjwt](https://github.com/jwtk/jjwt) 0.12.6
- Maven (wrapper included)

## How it works

1. `POST /auth/login` checks the password against the BCrypt hash in the database and returns a JWT.
2. On every other request, `JwtAuthFilter` reads the `Authorization: Bearer <token>` header and validates the token.
3. If the token is valid, the filter loads the user from the database, builds their authorities (roles + permissions) and puts them in the security context.
4. Endpoints are protected with `@PreAuthorize`, for example `hasRole('ADMIN')`.

### Data model

`User` ↔ `Role` ↔ `Permission`, with join tables `user_roles` and `role_permissions`. A user can have several roles and a role can have several permissions.

### One design decision worth explaining

The JWT only carries the username (as the subject), not the roles. Roles and permissions are looked up in the database on each request. That means a role change takes effect immediately instead of waiting for the token to expire. The price is one extra query per request, which could be reduced with a cache if it ever mattered.

## Running it locally

You need Java 21 and Docker.

Start the database:

```bash
docker compose up -d
```

The container listens on port **5433** on your machine (to avoid clashing with a local PostgreSQL on 5432).

Set a JWT secret (at least 32 characters) and start the app:

```powershell
$env:JWT_SECRET = "replace-this-with-a-long-random-string"
.\mvnw.cmd spring-boot:run
```

On Linux/macOS:

```bash
export JWT_SECRET="replace-this-with-a-long-random-string"
./mvnw spring-boot:run
```

The app runs on `http://localhost:8080`. On startup, `data.sql` seeds two users:

| username | password   | role  |
|----------|------------|-------|
| admin    | admin123   | ADMIN |
| user     | admin123   | USER  |

These credentials are for local development only.

## Trying it out

```powershell
# Log in
$r = Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login `
  -ContentType "application/json" `
  -Body '{"username":"admin","password":"admin123"}'

# Authenticated endpoint
Invoke-RestMethod -Uri http://localhost:8080/api/profile `
  -Headers @{Authorization="Bearer $($r.token)"}

# Admin-only endpoint
Invoke-RestMethod -Uri http://localhost:8080/api/admin `
  -Headers @{Authorization="Bearer $($r.token)"}
```

| Endpoint            | Access           |
|---------------------|------------------|
| `POST /auth/login`  | Public           |
| `GET /api/profile`  | Any logged-in user |
| `GET /api/admin`    | ADMIN role only  |

Expected responses: wrong password gives 401, a user without the ADMIN role calling `/api/admin` gets 403.

## Project layout

```
src/main/java/com/santiagosierra/auth_service/
├── config/        security configuration
├── controller/    REST endpoints
├── dto/           request/response objects
├── entity/        JPA entities
├── exception/     custom exceptions and global handler
├── repository/    Spring Data repositories
├── security/      JWT util and authentication filter
└── service/       login logic
```

## What's missing

Things I know are not there yet:

- Automated tests (integration tests with Testcontainers are next)
- Refresh tokens and token revocation: a stolen token is valid until it expires
- User registration and role management endpoints
- Caching of role/permission lookups

## License

MIT