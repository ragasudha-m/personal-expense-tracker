# Personal Expense Tracker

A REST API for personal expense management, built as a hands-on project to learn Spring Boot, Spring Security, and JWT-based authentication. Each user can register, log in, and manage only their own expenses.

## Tech Stack

- **Java 17**
- **Spring Boot 3.3** (Web, Data JPA, Security, Validation)
- **Spring Security 6** with stateless JWT authentication
- **JJWT 0.12** for token generation and validation
- **H2** in-memory database (dev)
- **Lombok** to reduce boilerplate
- **Gradle** build tool

## Architecture

Standard layered architecture:

```
controller/   → REST endpoints, request/response handling
service/      → business logic (interfaces + impl)
repository/   → Spring Data JPA repositories
entity/       → JPA-managed domain objects
dto/          → request/response objects (API boundary)
security/     → JWT service, security filter, security config
exception/    → custom exceptions + @RestControllerAdvice
```

Key design decisions:
- **DTOs separate from entities** — no entity leakage at the API boundary
- **Stateless JWT auth** — no server-side sessions; access tokens are self-contained and verified on every request
- **Per-user query scoping** — every data query (`findByUserAndCategory`, `findByUserAndExpenseId`, etc.) is scoped to the authenticated user, preventing IDOR vulnerabilities
- **Global exception handling** — `@RestControllerAdvice` maps custom exceptions to appropriate HTTP statuses

## Running locally

### Prerequisites

- Java 17+
- A JWT signing secret (generate one: `openssl rand -base64 32`)

### Setup

1. Clone the repository.
2. Export the JWT secret as an environment variable:

   ```bash
   export JWT_SECRET="paste-your-generated-secret-here"
   ```

3. Run the app:

   ```bash
   ./gradlew bootRun
   ```

The app starts on `http://localhost:8080`. The H2 console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:expensedb`, user: `sa`, no password).

## API Reference

All `/expenses/**` endpoints require a `Authorization: Bearer <token>` header.

| Method | Endpoint                                         | Auth | Description                       |
|--------|--------------------------------------------------|------|-----------------------------------|
| POST   | `/user/register`                                 | None | Register a new user               |
| POST   | `/auth/login`                                    | None | Exchange credentials for a JWT    |
| POST   | `/expenses`                                      | JWT  | Create an expense                 |
| GET    | `/expenses`                                      | JWT  | List all expenses for current user|
| GET    | `/expenses/{expenseId}`                          | JWT  | Get one expense by ID             |
| DELETE | `/expenses/{expenseId}`                          | JWT  | Delete an expense                 |
| GET    | `/expenses/category?category=food`               | JWT  | Filter expenses by category       |
| GET    | `/expenses/date?fromDate=...&toDate=...`         | JWT  | Filter expenses by date range     |

### Example: full flow

```bash
# 1. Register
curl -X POST http://localhost:8080/user/register \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","name":"Alice","password":"secret123"}'

# 2. Login → get a JWT
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"alice@example.com","password":"secret123"}'
# Response: {"accessToken":"eyJhbGc...","refreshToken":null,"expiresIn":900}

# 3. Create an expense (use the token from step 2)
curl -X POST http://localhost:8080/expenses \
  -H "Authorization: Bearer <accessToken>" \
  -H "Content-Type: application/json" \
  -d '{"category":"food","amount":12.50,"description":"Lunch","createdDate":"2026-06-15"}'

# 4. List your expenses
curl -X GET http://localhost:8080/expenses \
  -H "Authorization: Bearer <accessToken>"
```

## Authentication Flow

1. User registers via `POST /user/register`. The password is BCrypt-hashed before storage.
2. User logs in via `POST /auth/login`. Credentials are validated through Spring Security's `AuthenticationManager` (which uses a custom `UserDetailsService` and `BCryptPasswordEncoder`).
3. On successful login, the server issues an HS256-signed JWT containing the user's email as the `sub` claim and a 15-minute expiration.
4. For protected endpoints, the client sends `Authorization: Bearer <token>`. A custom `JwtAuthenticationFilter` (placed before `UsernamePasswordAuthenticationFilter` in the security chain) extracts the token, verifies the signature, loads the user, and populates the `SecurityContext`.
5. Downstream code reads the authenticated user via `SecurityContextHolder.getContext().getAuthentication().getName()`.

## What This Project Demonstrates

- Layered Spring Boot architecture with clean separation of concerns
- Custom Spring Security configuration (`SecurityFilterChain`, `AuthenticationManager`, `UserDetailsService`, `PasswordEncoder`)
- Stateless JWT authentication with a custom filter
- Domain modeling with JPA (`@Entity`, `@ManyToOne`, lazy fetching, derived query methods)
- DTO mapping and bean validation (`@Valid`, `@NotBlank`, `@Email`, etc.)
- Centralized exception handling with `@RestControllerAdvice`
- Per-user authorization at the repository level (no IDOR)
- Proper HTTP status codes and REST conventions (`201` for create, `204`/`200` for delete, `401` for unauthenticated, `404` for not-found, `409` for conflict)

## Future Improvements

This is a learning project; there's plenty of room to grow:

- **Refresh tokens** — currently only access tokens are issued
- **Method-level security** with `@PreAuthorize` for fine-grained authorization
- **Pagination** on list endpoints (`/expenses`, `/expenses/category`)
- **`BigDecimal` for monetary amounts** (currently `Double`)
- **Roles & authorities** — admin vs regular user
- **Tests** — unit tests for services, slice tests with `@WebMvcTest`, integration tests with `@SpringBootTest`
- **PostgreSQL** instead of in-memory H2 for production-like behavior
- **Containerization** with a `Dockerfile`
- **CI/CD** via GitHub Actions
