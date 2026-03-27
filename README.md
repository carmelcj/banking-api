# Banking Mini Core System

A simplified core banking backend built with Spring Boot 3.2, MySQL, and JPA. Handles customer onboarding, account management, fund transactions, audit logging, and account statements.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Database | MySQL 8+ |
| ORM | Spring Data JPA / Hibernate |
| Mapper | MapStruct 1.5.5 |
| Boilerplate | Lombok |
| API Docs | SpringDoc OpenAPI (Swagger UI) |
| Monitoring | Spring Boot Actuator |
| Testing | JUnit 5 + Mockito |

---

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

---

## Database Setup

```sql
CREATE DATABASE banking_db;
```

Ensure MySQL is running on `localhost:3306` with user `root` / password `root` (or update `application.properties`).

---

## Running the Application

```bash
# Clone the repository
git clone <your-repo-url>
cd banking-core-system

# Run with Maven wrapper
./mvnw spring-boot:run
```

The server starts on **http://localhost:8080**

---

## API Documentation

Swagger UI is available at:

```
http://localhost:8080/swagger-ui.html
```

Raw OpenAPI JSON:

```
http://localhost:8080/api-docs
```

---

## API Endpoints Summary

### Customer Management — `/api/v1/customers`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/customers` | Create customer + initial account |
| GET | `/api/v1/customers` | List all customers |
| GET | `/api/v1/customers/{id}` | Get customer by ID |
| PUT | `/api/v1/customers/{id}` | Update customer details |
| DELETE | `/api/v1/customers/{id}` | Soft deactivate customer |

### Account Management — `/api/v1/accounts`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/accounts` | Open a new account for existing customer |
| GET | `/api/v1/accounts/{accountNumber}` | Get account by account number |
| GET | `/api/v1/accounts/customer/{customerId}` | Get all accounts for a customer |
| DELETE | `/api/v1/accounts/{accountNumber}` | Soft deactivate account |

### Transaction Management — `/api/v1/transactions`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/transactions/deposit` | Deposit funds |
| POST | `/api/v1/transactions/withdraw` | Withdraw funds |
| POST | `/api/v1/transactions/transfer` | Transfer between accounts |
| GET | `/api/v1/transactions/account/{accountNumber}` | Full transaction history |
| GET | `/api/v1/transactions/{transactionRef}` | Get transaction by reference |

### Reports — `/api/v1/reports`

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/reports/statement/{accountNumber}?from=&to=` | Account statement for date range |
| GET | `/api/v1/reports/daily/{accountNumber}?date=` | Daily mini-statement |

---

## Sample Request Bodies

### Create Customer
```json
POST /api/v1/customers
{
  "firstName": "Ravi",
  "lastName": "Kumar",
  "email": "ravi.kumar@example.com",
  "phone": "9876543210",
  "address": "123 Anna Salai, Chennai",
  "panNumber": "ABCDE1234F",
  "accountType": "SAVINGS"
}
```

### Deposit
```json
POST /api/v1/transactions/deposit
{
  "accountNumber": "SAV0000000001",
  "amount": 5000.00,
  "description": "Initial deposit"
}
```

### Transfer
```json
POST /api/v1/transactions/transfer
{
  "fromAccountNumber": "SAV0000000001",
  "toAccountNumber": "CUR0000000002",
  "amount": 1000.00,
  "description": "Rent payment"
}
```

---

## Transaction Rules

- Savings account minimum balance: ₹500
- Current account minimum balance: ₹0
- Maximum withdrawal per transaction: ₹2,00,000
- Maximum transfer per transaction: ₹5,00,000
- PAN number is immutable after customer creation
- Accounts and customers use soft delete (never hard deleted)

---

## Running Tests

```bash
./mvnw test
```

Test classes:
- `TransactionServiceImplTest` — deposit, withdrawal, transfer scenarios
- `AccountServiceImplTest` — account CRUD and deactivation
- `CustomerServiceImplTest` — customer lifecycle
- `ValidationUtilTest` — edge case validation logic

---

## Actuator Health Check

```
GET http://localhost:8080/actuator/health
```

---

## Project Structure

```
src/main/java/stackly/banking_core_system/
├── audit/          # AOP-based audit aspect
├── config/         # App, Swagger, Logging config
├── constants/      # AppConstants, ErrorMessages
├── controller/     # REST controllers
├── dto/            # Request and response DTOs
├── entity/         # JPA entities + enums
├── exception/      # Custom exceptions + GlobalExceptionHandler
├── mapper/         # MapStruct mappers
├── repository/     # Spring Data JPA repositories
├── service/        # Service interfaces + implementations
└── util/           # DateUtil, ValidationUtil
```
