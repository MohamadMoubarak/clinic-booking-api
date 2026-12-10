# Clinic Booking API

[![CI](https://github.com/MohamadMoubarak/clinic-booking-api/actions/workflows/ci.yml/badge.svg)](https://github.com/MohamadMoubarak/clinic-booking-api/actions/workflows/ci.yml)

A REST API for booking doctor appointments, with JWT authentication, role-based access,
per-user data ownership, and protection against double booking under concurrent requests.

## Features
- Register and log in; JWT access tokens (HS256, 1 hour). Roles: `PATIENT` and `ADMIN`.
- Doctors: anyone can read; only admins can create or delete.
- Appointments: 30-minute slots stored in UTC. Patients see and cancel only their own; admins see all.
- No double booking, even when many requests arrive at the same moment (PostgreSQL exclusion constraint).
- Consistent error responses as RFC 9457 Problem Details.
- Interactive API documentation with Swagger UI.

## Tech stack
Java 27 · Spring Boot 4.2 (Web MVC, Data JPA, Validation, Security, OAuth2 Resource Server) ·
PostgreSQL 19 · Flyway · springdoc-openapi · JUnit 5 · Testcontainers · Docker · GitHub Actions

## Run with Docker
1. Copy `.env.example` to `.env` and set your own values (`JWT_SECRET` needs at least 32 characters).
2. Start the app and the database:
   ```
   docker compose up --build
   ```
3. Open http://localhost:8080/swagger-ui.html, register, log in, click **Authorize**, and paste the `accessToken`.

### Make a user an admin
Admins can't be created through the API. Register normally, then:
```
docker compose exec db psql -U clinic_app -d clinic -c "UPDATE users SET role = 'ADMIN' WHERE email = 'admin@example.test';"
```
Log in again to get a token with the new role.

## Run the tests
Docker must be running (Testcontainers starts a real PostgreSQL):
```
./mvnw verify
```

## API overview
| Method | Path | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/auth/me` | Logged in |
| GET | `/api/doctors`, `/api/doctors/{id}` | Public |
| POST, DELETE | `/api/doctors`, `/api/doctors/{id}` | Admin |
| POST | `/api/appointments` | Logged in |
| GET | `/api/appointments/mine` | Logged in |
| GET | `/api/appointments/{id}` | Owner or admin |
| GET | `/api/appointments?doctorId=` | Own appointments (admin: all) |
| DELETE | `/api/appointments/{id}` | Owner or admin |

## Security decisions
- Passwords are hashed with BCrypt and never returned.
- Stateless JWT: signature verified, algorithm pinned to HS256, issuer checked. The secret comes from the environment.
- The appointment owner is taken from the signed token, never from the request body.
- Another user's appointment returns **404, not 403**, so its existence is not revealed (prevents IDOR / BOLA).
- Unknown email and wrong password return the same error.
- Double booking is prevented by the database, not only by a Java check. A test with 20 parallel
  requests shows the Java check alone allows duplicates.
- The container runs as a non-root user; the database is not exposed outside the Docker network;
  secrets live in `.env`, which is never committed. CI runs with read-only permissions.

## Known limitations
- Login response time can reveal whether an email is registered, and registration returns 409 for a taken email.
- A role change applies only after the user logs in again (tokens are not revoked before they expire).
- Patients can't see which slots are free; a "free slots" endpoint would fix that.
- No refresh tokens and no rate limiting yet.