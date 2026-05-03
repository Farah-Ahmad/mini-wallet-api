# Mini Wallet API

A fintech-style backend project built with Java, Spring Boot, and MySQL.

The project simulates a simple wallet system where users can create wallets, deposit money, withdraw money, check balances, and view transaction history.

This project was built to practice backend development concepts commonly used in banking and fintech systems, including REST APIs, layered architecture, Spring Data JPA, database persistence, validation, transaction management, Docker, testing, and Kafka-based event messaging.

---

## Tech Stack

- Java 17
- Spring Boot
- Spring Web / Spring MVC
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

## Features

- Create users
- Create one wallet per user
- Prevent duplicate user emails
- Deposit money into a wallet
- Withdraw money from a wallet
- Prevent withdrawal when balance is insufficient
- Check wallet balance
- View wallet transaction history
- Store users, wallets, and transactions in MySQL
- Use JPA entity relationships
- Use DTOs for clean API responses
- Validate request bodies
- Return proper HTTP status codes
- Use `@Transactional` for deposit and withdrawal operations
- Publish transaction events to Kafka
- Consume Kafka transaction events
- API documentation using Swagger / OpenAPI
- Unit tests using JUnit 5 and Mockito
- Docker setup for local development
- Basic CI/CD configuration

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
            └── service
```

---

## Architecture

The project follows a layered backend architecture:

```text
Client / Postman / Swagger
        ↓
Controller
        ↓
Service
        ↓
Repository
        ↓
MySQL Database
```

Kafka is used to publish and consume transaction events:

```text
Deposit / Withdraw
        ↓
TransactionCreatedEvent
        ↓
Kafka Producer
        ↓
wallet-transactions topic
        ↓
Kafka Consumer
```

---

## Database Entities

### User

Represents an application user.

Fields:

- `id`
- `name`
- `email`

Business rule:

- Email must be unique.

---

### Wallet

Represents a user's wallet.

Fields:

- `id`
- `user`
- `balance`

Business rule:

- Each user can have only one wallet.

---

### Transaction

Represents a wallet transaction.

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
| POST | `/api/users` | Create a new user |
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
| POST | `/api/wallets/user/{userId}` | Create wallet for user |
| GET | `/api/wallets` | Get all wallets |
| GET | `/api/wallets/{walletId}` | Get wallet by ID |
| GET | `/api/wallets/{walletId}/balance` | Get wallet balance |
| POST | `/api/wallets/{walletId}/deposit` | Deposit money |
| POST | `/api/wallets/{walletId}/withdraw` | Withdraw money |
| GET | `/api/wallets/{walletId}/transactions` | Get wallet transaction history |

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

## Swagger / OpenAPI

After running the application, open:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

---

## Running Locally

### Prerequisites

- Java 17+
- Maven
- MySQL
- Docker Desktop optional
- Postman optional

---

### Run with Local MySQL

Create the database:

```sql
CREATE DATABASE mini_wallet_db;
```

Update `application.properties` with your local MySQL credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/mini_wallet_db
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

Run the application:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

---

## Running with Docker Compose

Start MySQL, Kafka, and the Spring Boot application:

```bash
docker compose up --build
```

Stop containers:

```bash
docker compose down
```

Stop containers and remove database volume:

```bash
docker compose down -v
```

---

## Running Tests

Run all tests:

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

The project includes service-layer unit tests using JUnit 5 and Mockito.

Tested business logic includes:

- Creating users
- Checking duplicate emails
- Creating wallets
- Preventing duplicate wallets
- Deposits
- Withdrawals
- Insufficient balance
- Transaction history

---

## Kafka Event Flow

After each deposit or withdrawal, the application publishes a transaction event to Kafka.

Topic:

```text
wallet-transactions
```

Example event message:

```text
transactionId=1, walletId=1, type=DEPOSIT, amount=100, balanceAfter=100
```

The project includes:

- Kafka topic configuration
- Kafka producer
- Kafka consumer
- Transaction event model

This demonstrates the basic idea of event-driven communication, which can be used in real systems for auditing, notifications, reporting, or integration with other services.

---

## CI/CD

The project includes basic CI configuration for:

- GitHub Actions
- GitLab CI/CD

The pipeline runs:

- Maven tests
- Application build

---

## Future Improvements

Planned improvements:

- Add Spring Security and authentication
- Add role-based authorization
- Add integration tests
- Add Flyway or Liquibase for database migrations
- Add logging with structured logs
- Add monitoring with Prometheus and Grafana
- Add better Kafka message serialization using JSON
- Add OpenAPI request/response schema details
- Add pagination for users, wallets, and transactions
- Add account locking or fraud checks for financial operations
- Add PostgreSQL support
- Split the project into microservices

---

## Learning Goals

This project helped me practice:

- Java backend development
- REST API design
- HTTP methods and status codes
- Spring Boot controllers and services
- Spring Data JPA repositories
- MySQL persistence
- JPA relationships
- DTO-based request and response modeling
- Validation and error handling
- Transaction management using `@Transactional`
- Unit testing with JUnit and Mockito
- Docker-based local development
- Kafka producer and consumer basics
- CI/CD pipeline configuration

---

## Author

Farah Ahmad