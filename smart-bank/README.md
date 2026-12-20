# 🏦 Smart Bank - Microservices & AI Banking Ecosystem

A production-grade, event-driven banking application built with **Spring Boot 3.3.4, Spring Cloud (Eureka & API Gateway), Apache Kafka, MySQL, MongoDB, Spring AI**, and an **Angular 18** Single-Page Application.

---

## 🏗️ Architecture Overview

```mermaid
graph TD
    Client[Angular Frontend :4200] -->|REST API| Gateway[Spring Cloud API Gateway :8080]
    Gateway --> ServiceRegistry[Eureka Discovery Server :8761]
    
    Gateway --> AccountService[Account Service :8082\nMySQL + Kafka Producer]
    Gateway --> TransactionService[Transaction Service :8083\nMySQL + SAGA Transfers + Kafka Producer]
    Gateway --> NotificationService[Notification Service :8085\nMongoDB + Kafka Consumer]
    Gateway --> AuditService[Audit & Activity Service :8084\nMongoDB + Kafka Consumer]
    Gateway --> AIAdvisorService[Spring AI Advisor Service :8086\nFinancial Assistant & Insights]

    AccountService -->|account.created\naccount.balance.updated| KafkaBroker[(Apache Kafka :9092)]
    TransactionService -->|transaction.completed\nbank.notification\nbank.audit.log| KafkaBroker

    KafkaBroker -->|Event Consumer| NotificationService
    KafkaBroker -->|Event Consumer| AuditService
```

---

## 📦 Multi-Module Project Structure

| Module | Port | Technology | Purpose |
| :--- | :--- | :--- | :--- |
| **`common-library`** | — | Core Java, Jackson | Shared DTOs and Kafka domain event records |
| **`service-registry`** | `8761` | Spring Cloud Netflix Eureka | Dynamic service discovery and health monitoring |
| **`api-gateway`** | `8080` | Spring Cloud Gateway | Unified routing, rate-limiting, and CORS for Angular |
| **`account-service`** | `8082` | Spring Data JPA, MySQL, Kafka | Account creation, balances, credit/debit with pessimistic locks |
| **`transaction-service`** | `8083` | Spring Data JPA, OpenFeign, Kafka | Fund transfers, deposits, withdrawals, ledger |
| **`notification-service`**| `8085` | Spring Data MongoDB, Kafka Consumer | Asynchronous transaction alerts, email/SMS log |
| **`audit-service`** | `8084` | Spring Data MongoDB, Kafka Consumer | Immutable compliance and audit trails |
| **`ai-advisor-service`** | `8086` | Spring AI, OpenFeign | RAG Q&A, spending breakdown, budgeting recommendations |
| **`smart-bank-ui`** | `4200` | Angular 18 (Standalone) | Modern dashboard, live transfer UI, AI Chatbox |

---

## 🚀 Quick Start Guide

### Step 1: Start Infrastructure with Docker
Run the following in `smart-bank/`:
```bash
docker-compose up -d
```
This starts:
- **MySQL 8.0** (`localhost:3306`) with `account_db` & `transaction_db`
- **MongoDB 6.0** (`localhost:27017`) for notifications & audit logs
- **Apache Kafka + Zookeeper** (`localhost:9092`, `2181`)
- **Kafka UI** (`http://localhost:8088`)

---

### Step 2: Start Backend Microservices (In Order)

1. **`service-registry`**:
   ```bash
   mvn spring-boot:run -f service-registry/pom.xml
   ```
   *Dashboard available at http://localhost:8761*

2. **`api-gateway`**:
   ```bash
   mvn spring-boot:run -f api-gateway/pom.xml
   ```

3. **`account-service`**:
   ```bash
   mvn spring-boot:run -f account-service/pom.xml
   ```

4. **`transaction-service`**:
   ```bash
   mvn spring-boot:run -f transaction-service/pom.xml
   ```

5. **`notification-service`**:
   ```bash
   mvn spring-boot:run -f notification-service/pom.xml
   ```

6. **`audit-service`**:
   ```bash
   mvn spring-boot:run -f audit-service/pom.xml
   ```

7. **`ai-advisor-service`**:
   ```bash
   mvn spring-boot:run -f ai-advisor-service/pom.xml
   ```

---

### Step 3: Start the Angular Frontend
Navigate to `smart-bank-ui/`:
```bash
cd smart-bank-ui
npm install
npm start
```
Open **`http://localhost:4200`** in your browser.

---

## 📡 Key REST Endpoints (via Gateway :8080)

### Account Service
- `POST /api/v1/accounts` — Open a new bank account
- `GET /api/v1/accounts/{accountNumber}` — Retrieve account details
- `GET /api/v1/accounts/customer/{customerId}` — List customer accounts
- `GET /api/v1/accounts/{accountNumber}/balance` — Get balance
- `PATCH /api/v1/accounts/{accountNumber}/balance` — Update balance (debit/credit)

### Transaction Service
- `POST /api/v1/transfers` — Initiate instant fund transfer between accounts
- `POST /api/v1/transactions/deposit` — Deposit funds into account
- `POST /api/v1/transactions/withdraw` — Withdraw cash
- `GET /api/v1/transactions/customer/{customerId}` — Transaction history

### Spring AI Assistant & Insights
- `POST /api/v1/ai/chat` — Conversational banking AI
- `GET /api/v1/ai/insights/customer/{customerId}` — Spending health score & recommendations

### Notifications & Audit
- `GET /api/v1/notifications/customer/{customerId}` — Customer alert stream
- `GET /api/v1/audit/customer/{customerId}` — Immutable audit records
