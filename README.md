# Mini Wallet API

Mini Wallet API is a backend project I built to practice Java, Spring Boot, and MySQL in a fintech-style use case.

The idea is simple: a user can create a wallet, deposit money, withdraw money, check the current balance, and view transaction history.

I started the project step by step, first with simple in-memory data, then moved to MySQL using Spring Data JPA. After that, I added validation, DTOs, error handling, tests, Docker, Swagger documentation, and a basic Kafka event flow.

The goal of this project was not only to make the API work, but also to understand how a real backend application is structured.

---

## Main Technologies

- Java 17
- Spring Boot
- Spring Web
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- JUnit 5
- Mockito
- Docker
- Docker Compose
- Apache Kafka
- Swagger / OpenAPI

---

## What the API Can Do

- Create users
- Prevent duplicate user emails
- Create one wallet per user
- Deposit money into a wallet
- Withdraw money from a wallet
- Prevent withdrawals when the balance is not enough
- Check wallet balance
- View transaction history
- Store data in MySQL
- Return clean API responses using DTOs
- Validate request bodies
- Return proper HTTP status codes
- Publish transaction events to Kafka after deposits and withdrawals

---

## Project Structure

```text
src
├── main
│   ├── java
│   │   └── com.farah.mini_wallet_api
│   │       ├── config
│   │       ├── controller
│   │       ├── dto
│   │       ├── event
│   │       ├── exception
│   │       ├── model
│   │       ├── repository
│   │       └── service
│   └── resources
│       └── application.properties
└── test
    └── java
        └── com.farah.mini_wallet_api
            ├── MiniWalletApiApplicationTests.java
            ├── UserServiceTest.java
            └── WalletServiceTest.java
```

---

## How the Project Is Structured

The project follows a simple layered structure:

```text
Controller
   ↓
Service
   ↓
Repository
   ↓
Database
```

### Controller

Handles HTTP requests and responses.

### Service

Contains the business logic, such as deposit, withdraw, and wallet creation.

### Repository

Handles database operations using Spring Data JPA.

### Model

Contains the JPA entities: `User`, `Wallet`, and `Transaction`.

### DTO

Used to return cleaner API responses instead of exposing the full entity objects directly.

---

## Database Models

### User

Represents a user in the system.

Fields:

- `id`
- `name`
- `email`

Rule:

- Email must be unique.

---

### Wallet

Represents a user wallet.

Fields:

- `id`
- `user`
- `balance`

Rule:

- Each user can have only one wallet.

---

### Transaction

Represents a deposit or withdrawal operation.

Fields:

- `id`
- `wallet`
- `type`
- `amount`
- `balanceAfter`
- `createdAt`

Transaction types:

- `DEPOSIT`
- `WITHDRAWAL`

---

## API Endpoints

### Health

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/health` | Check if the API is running |

---

### Users

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/users` | Create a user |
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |

Example request:

```json
{
  "name": "Farah",
  "email": "farah@example.com"
}
```

Example response:

```json
{
  "id": 1,
  "name": "Farah",
  "email": "farah@example.com"
}
```

---

### Wallets

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/wallets/user/{userId}` | Create a wallet for a user |
| GET | `/api/wallets` | Get all wallets |
| GET | `/api/wallets/{walletId}` | Get wallet by ID |
| GET | `/api/wallets/{walletId}/balance` | Get wallet balance |
| POST | `/api/wallets/{walletId}/deposit` | Deposit money |
| POST | `/api/wallets/{walletId}/withdraw` | Withdraw money |
| GET | `/api/wallets/{walletId}/transactions` | Get wallet transactions |

Deposit / withdraw request:

```json
{
  "amount": 100
}
```

Transaction response:

```json
{
  "id": 1,
  "walletId": 1,
  "type": "DEPOSIT",
  "amount": 100,
  "balanceAfter": 100,
  "createdAt": "2026-05-03T10:30:00"
}
```

---

## Error Handling

The API returns proper HTTP status codes.

Examples:

| Status | Meaning |
|---|---|
| `201 Created` | Resource created successfully |
| `400 Bad Request` | Invalid request or validation error |
| `404 Not Found` | User or wallet not found |
| `409 Conflict` | Duplicate email or user already has a wallet |

Example error response:

```json
{
  "message": "User not found"
}
```

Validation errors return a list of messages:

```json
[
  "Amount must be greater than zero"
]
```

---

## Swagger Documentation

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON is available at:

```text
http://localhost:8080/v3/api-docs
```

---

## Running the Project Locally

### Requirements

- Java 17+
- Maven
- MySQL
- Docker Desktop, optional
- Postman, optional

---

### Run with Local MySQL

Create the database:

```sql
CREATE DATABASE mini_wallet_db;
```

Update `application.properties` if needed:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mini_wallet_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

Run the project:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

---

## Running with Docker Compose

The project includes a Docker Compose setup for:

- MySQL
- Kafka
- Spring Boot application

Run:

```bash
docker compose up --build
```

Stop containers:

```bash
docker compose down
```

Stop containers and remove database data:

```bash
docker compose down -v
```

---

## Tests

Run tests:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

I added unit tests for the service layer using JUnit 5 and Mockito.

The tests cover:

- Creating users
- Checking if an email already exists
- Creating wallets
- Preventing duplicate wallets
- Deposits
- Withdrawals
- Insufficient balance
- Transaction history retrieval

---

## Kafka Event Flow

After each deposit or withdrawal, the application publishes a transaction event.

Topic:

```text
wallet-transactions
```

Example message:

```text
transactionId=1, walletId=1, type=DEPOSIT, amount=100, balanceAfter=100
```

The project includes:

- Kafka topic configuration
- Kafka producer
- Kafka consumer
- Transaction event model

I added this part to understand the basic idea of event-driven communication. In a larger system, this kind of event could be used for audit logs, notifications, reporting, or communication with other services.

---

## CI/CD

The project includes basic CI configuration for:

- GitHub Actions
- GitLab CI/CD

The pipeline runs:

- Maven tests
- Application build

---

## What I Learned

While building this project, I practiced:

- Building REST APIs with Spring Boot
- Structuring a backend project using controller, service, and repository layers
- Working with MySQL using Spring Data JPA
- Creating JPA relationships between entities
- Using DTOs for cleaner responses
- Handling validation and errors
- Using `@Transactional` for deposit and withdrawal operations
- Writing unit tests with JUnit and Mockito
- Running the project with Docker Compose
- Publishing and consuming Kafka messages
- Writing basic CI/CD configuration

---

## Future Improvements

Things I would like to improve next:

- Add Spring Security with basic authentication
- Add a dedicated request DTO for creating users
- Add integration tests for the REST APIs
- Use Flyway or Liquibase for database migrations
- Send Kafka messages as JSON instead of plain text
- Add pagination for users, wallets, and transactions
- Add better logging
- Try PostgreSQL as another database option
- Explore how the project could be split into smaller services

---

## Author

Farah Ahmad