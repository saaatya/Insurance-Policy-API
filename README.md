# Insurance Policy Management API

A production-style REST API for managing insurance policies — built with Java 21, Spring Boot 3, Spring Security (JWT), and PostgreSQL. Demonstrates real-world patterns used in regulated financial and insurance backend systems.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security + JWT (jjwt 0.12) |
| ORM | Spring Data JPA + Hibernate |
| Database | PostgreSQL |
| Testing | JUnit 5 + Mockito + Testcontainers |
| Build | Maven |

---

## Features

- JWT-based authentication with role-based access control (USER, AGENT, ADMIN)
- Full CRUD for insurance policies (LIFE, HEALTH, AUTO, HOME, TERM)
- Policy lifecycle state management (PENDING, ACTIVE, SUSPENDED, CANCELLED, EXPIRED)
- Paginated policy queries by holder ID and status
- Expiring policies lookup (configurable days ahead)
- Optimized PostgreSQL queries with indexed columns
- HikariCP connection pooling configuration
- Global exception handling with RFC 9457 Problem Details
- Input validation with Jakarta Validation

---

## API Endpoints

### Auth
```
POST /api/v1/auth/register    - Register new user
POST /api/v1/auth/login       - Login and receive JWT token
```

### Policies
```
POST   /api/v1/policies                    - Create policy         (AGENT, ADMIN)
GET    /api/v1/policies/{policyNumber}     - Get policy by number  (USER, AGENT, ADMIN)
GET    /api/v1/policies/holder/{holderId}  - Get by holder         (USER, AGENT, ADMIN)
GET    /api/v1/policies/status/{status}    - Get by status         (AGENT, ADMIN)
PATCH  /api/v1/policies/{policyNumber}     - Update policy         (AGENT, ADMIN)
DELETE /api/v1/policies/{policyNumber}     - Cancel policy         (ADMIN)
GET    /api/v1/policies/expiring           - Get expiring policies (AGENT, ADMIN)
```

---

## Running Locally

### Prerequisites
- Java 21
- Docker (for PostgreSQL)
- Maven

### Start PostgreSQL
```bash
docker run -d \
  --name insurance-db \
  -e POSTGRES_DB=insurance_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:15
```

### Run the application
```bash
mvn spring-boot:run
```

### Run tests
```bash
mvn test
```

---

## Sample Request

**Login:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "agent1", "password": "password"}'
```

**Create Policy:**
```bash
curl -X POST http://localhost:8080/api/v1/policies \
  -H "Authorization: Bearer <your_token>" \
  -H "Content-Type: application/json" \
  -d '{
    "policyHolderName": "Jane Smith",
    "policyHolderId": 1,
    "type": "LIFE",
    "coverageAmount": 500000.00,
    "premiumAmount": 1200.00,
    "startDate": "2025-01-01",
    "endDate": "2035-01-01"
  }'
```

---

## Project Structure

```
src/main/java/com/satya/insurance/
├── config/          - Security configuration
├── controller/      - REST controllers
├── dto/             - Request/Response records
├── entity/          - JPA entities
├── exception/       - Custom exceptions + global handler
├── repository/      - Spring Data JPA repositories
├── security/        - JWT service + auth filter
└── service/         - Business logic
```

---

## Key Design Decisions

- **Records for DTOs** - Java 21 records keep DTOs immutable and concise
- **Stateless JWT auth** - No server-side session storage
- **@PreAuthorize** - Method-level security for fine-grained role control
- **Problem Details (RFC 9457)** - Standard error response format
- **HikariCP tuning** - Connection pool sized for production load
- **Indexed columns** - policyNumber, policyHolderId, status indexed for query performance
