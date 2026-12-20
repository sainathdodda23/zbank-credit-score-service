# 🏦 Z Bank – Credit Score Service

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-orange?logo=openjdk" />
  <img src="https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen?logo=springboot" />
  <img src="https://img.shields.io/badge/Apache%20Kafka-Event--Driven-black?logo=apachekafka" />
  <img src="https://img.shields.io/badge/MySQL-Database-blue?logo=mysql" />
  <img src="https://img.shields.io/badge/Maven-Build%20Tool-C71A36?logo=apachemaven" />
</p>

<p align="center">
  <b>⚡ Event-driven credit score processing powered by Spring Boot, Apache Kafka and MySQL.</b>
</p>

---

## 🌟 About the Project

The **Z Bank Credit Score Service** is a backend microservice responsible for evaluating credit-card applications and calculating applicant credit scores.

It uses an event-driven architecture to asynchronously consume application events, calculate credit scores, persist results in MySQL, and publish score-calculation events to downstream microservices.

## ✨ Key Features

- ⚡ **Event-driven processing** using Apache Kafka.
- 📊 **Credit score calculation** based on salary and existing credit cards.
- 🔄 **Duplicate event detection** using processed event history.
- 💾 **Transactional persistence** using Spring Data JPA and MySQL.
- 🚀 **Asynchronous communication** between microservices.
- 🛡️ **Post-commit event publishing** to avoid publishing before database commit.
- 🧩 **Microservice architecture** with independent service responsibilities.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| ☕ Java 17 | Programming language |
| 🍃 Spring Boot 4.2.0 | Application framework |
| 📨 Apache Kafka | Event-driven communication |
| 🗄️ MySQL | Relational database |
| 🔗 Spring Data JPA | Database persistence |
| ⚙️ Hibernate | ORM |
| 📦 Maven | Build management |
| 🧰 Lombok | Boilerplate reduction |

## 🏗️ Architecture & Event Flow

```text
       📝 Application Service
                 |
                 | ApplicationSubmittedEvent
                 v
       📨 Kafka: application-submitted
                 |
                 v
       🏦 Credit Score Service
          |
          |-- 🔍 Validate Event
          |-- 🔄 Check Duplicate Event
          |-- 📊 Calculate Credit Score
          |
          v
       🗄️ MySQL Database
          |
          |-- credit_score
          |-- event_history
          |
          | After DB transaction commits
          v
       📨 Kafka: credit-score-calculated
                 |
                 v
          💳 Card Service
```

### 🔄 Event Processing Steps

1. 📝 Application Service submits a credit-card application.
2. 📨 Kafka receives the `application-submitted` event.
3. 🎧 Credit Score Service consumes the event.
4. 🔍 The service validates the event and checks for duplicates.
5. 📊 Credit score is calculated using business rules.
6. 💾 Score and event history are saved in MySQL.
7. 🚀 After transaction commit, the service publishes `credit-score-calculated`.
8. 💳 Downstream services can continue the application workflow.

## 📊 Credit Score Calculation Rules

| Business Condition | Score | Status |
|---|---:|---|
| 💳 Existing cards ≥ 2 | 300 | `CALCULATED` |
| 💰 Annual salary > 200,000 | 500 | `CALCULATED` |
| 💰 Annual salary > 50,000 and < 200,000 | 150 | `CALCULATED` |
| 📄 Annual salary < 50,000 | 50 | `ADDITIONAL_DOCUMENTS_REQUIRED` |

> ⚠️ **Note:** Existing credit-card count is evaluated first. Salary values exactly equal to 50,000 or 200,000 currently result in an exception.

## 📁 Project Structure

```text
📦 credit-score-service
 ┣ 📂 src
 ┃ ┣ 📂 main
 ┃ ┃ ┣ 📂 java/com/zbank/creditscore
 ┃ ┃ ┃ ┣ 📂 consumer
 ┃ ┃ ┃ ┃ ┗ 📄 ApplicationSubmittedConsumer.java
 ┃ ┃ ┃ ┣ 📂 dto
 ┃ ┃ ┃ ┃ ┣ 📄 ApplicationSubmittedEvent.java
 ┃ ┃ ┃ ┃ ┗ 📄 CreditScoreCalculatedEvent.java
 ┃ ┃ ┃ ┣ 📂 entity
 ┃ ┃ ┃ ┃ ┣ 📄 CreditScore.java
 ┃ ┃ ┃ ┃ ┗ 📄 ProcessedEvent.java
 ┃ ┃ ┃ ┣ 📂 producer
 ┃ ┃ ┃ ┃ ┗ 📄 CreditScoreEventProducer.java
 ┃ ┃ ┃ ┣ 📂 repository
 ┃ ┃ ┃ ┃ ┣ 📄 CreditScoreRepository.java
 ┃ ┃ ┃ ┃ ┗ 📄 ProcessedEventRepository.java
 ┃ ┃ ┃ ┣ 📂 service
 ┃ ┃ ┃ ┃ ┣ 📄 CreditScoreService.java
 ┃ ┃ ┃ ┃ ┗ 📄 CreditScoreServiceImpl.java
 ┃ ┃ ┃ ┗ 📄 CreditScoreApplication.java
 ┃ ┃ ┗ 📂 resources
 ┃ ┃   ┗ 📄 application.properties
 ┃ ┗ 📂 test
 ┃   ┗ 📄 CreditScoreApplicationTests.java
 ┣ 📄 pom.xml
 ┗ 📄 README.md
```

## 🚀 Getting Started

### 📋 Prerequisites

- ☕ JDK 17
- 🗄️ MySQL
- 📨 Apache Kafka
- 🔧 Git
- 📦 Maven (or use the included Maven Wrapper)

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/sainathdodda23/zbank-credit-score-service.git
cd zbank-credit-score-service
```

### 2️⃣ Create MySQL Database

```sql
CREATE DATABASE zbank_credit_card_db;
```

### 3️⃣ Configure Database Credentials

The service uses environment-based password configuration.

**Windows PowerShell:**

```powershell
$env:DB_PASSWORD = "your_mysql_password"
```

### 4️⃣ Start Apache Kafka

Make sure Kafka is running at:

```text
localhost:9092
```

Create the required topics if they do not already exist:

```bash
kafka-topics.sh --bootstrap-server localhost:9092 --create --topic application-submitted --partitions 3 --replication-factor 1

kafka-topics.sh --bootstrap-server localhost:9092 --create --topic credit-score-calculated --partitions 3 --replication-factor 1
```

### 5️⃣ Build & Run the Application

**Windows:**

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

Or run `CreditScoreApplication.java` directly from IntelliJ IDEA.

🎉 Application URL:

`http://localhost:8082`

## 📨 Kafka Event Examples

### 📥 Incoming Event – `application-submitted`

```json
{
  "eventId": 8,
  "applicationId": 11,
  "annualSalary": 75000.00,
  "existingCreditCards": 1
}
```

### 📤 Outgoing Event – `credit-score-calculated`

```json
{
  "eventId": 8,
  "applicationId": 11,
  "creditScore": 150,
  "status": "CALCULATED"
}
```

## 🗄️ Database Tables

### 📊 `credit_score`

Stores calculated credit-score information.

- `id`
- `application_id`
- `score`
- `status`
- `calculated_at`

### 🔄 `event_history`

Tracks processed Kafka events.

- `id`
- `event_id`
- `event_type`
- `processed_at`

## 🔐 Reliability & Duplicate Event Handling

- 🔍 Validates incoming Kafka events.
- 🔄 Checks processed event IDs to ignore duplicates.
- 💾 Saves score and event history in a single database transaction.
- 🚀 Publishes the outgoing event only after the transaction commits.

## ⚙️ Application Configuration

Main configuration file:

`src/main/resources/application.properties`

| Property | Value |
|---|---|
| Application Port | `8082` |
| Database | `zbank_credit_card_db` |
| Kafka Bootstrap Server | `localhost:9092` |
| Consumer Group | `credit-score-service` |
| Incoming Topic | `application-submitted` |
| Outgoing Topic | `credit-score-calculated` |

## 🔗 Related Microservices

- 📝 [Z Bank Application Service](https://github.com/sainathdodda23/zbank-application-service)
- 📊 [Z Bank Credit Score Service](https://github.com/sainathdodda23/zbank-credit-score-service)

## 👨‍💻 Author

**Sainath Dodda**

- 🐙 GitHub: [sainathdodda23](https://github.com/sainathdodda23)
- 💼 LinkedIn: [Sainath Dodda](https://www.linkedin.com/in/sainath-dodda/)

---

<p align="center">
  ⭐ If you find this project interesting, consider giving it a star!
</p>

<p align="center">
  🚀 Built with Java, Spring Boot, Apache Kafka & MySQL
</p>
