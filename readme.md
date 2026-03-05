# Spring Boot gRPC Microservices Playground

A **distributed microservices playground** demonstrating how to build a **REST orchestrator that communicates with multiple services using gRPC**.

This project simulates a **real production architecture** where:

* External clients communicate using **REST APIs**
* Internal services communicate using **gRPC**
* Services are **independently deployable**
* Data flows through an **orchestrator (gateway-like service)**

The system currently implements:

* **User Service**
* **Record Service**
* **Parent Orchestrator Service**

---

# Why gRPC?

Most large-scale distributed systems rely on **binary RPC protocols** internally rather than JSON REST.

Reasons include:

| Feature        | REST     | gRPC             |
| -------------- | -------- | ---------------- |
| Protocol       | HTTP/1.1 | HTTP/2           |
| Serialization  | JSON     | Protocol Buffers |
| Payload Size   | Large    | Very small       |
| Speed          | Moderate | Very fast        |
| Streaming      | Limited  | Native streaming |
| Strong typing  | No       | Yes              |
| Contract first | Optional | Required         |

gRPC is widely used in companies like:

* Google
* Netflix
* Square
* Dropbox

Because **microservices must communicate efficiently**.

---

# What this project demonstrates

This project demonstrates:

* REST → gRPC orchestration
* Microservice communication
* Protobuf contract definition
* gRPC server + client configuration
* Spring Boot gRPC integration
* Distributed architecture testing
* Load testing with **k6**
* API testing with **Postman**

---

# System Architecture

```
                ┌────────────────────┐
                │     Client Apps     │
                │ (Postman / k6 / UI) │
                └─────────┬───────────┘
                          │ REST
                          ▼
                ┌────────────────────┐
                │ Parent Orchestrator │
                │  Spring Boot REST   │
                │  gRPC Clients       │
                └─────────┬───────────┘
                          │
            ┌─────────────┴─────────────┐
            │                           │
            ▼                           ▼
     ┌───────────────┐           ┌───────────────┐
     │  User Service  │           │ Record Service │
     │ Spring Boot    │           │ Spring Boot    │
     │ gRPC Server    │           │ gRPC Server    │
     └───────────────┘           └───────────────┘
            │                           │
            ▼                           ▼
       PostgreSQL                 PostgreSQL
```

---

# Architecture Flow

Example flow: **Create Record**

```
Client
  │
  │ HTTP POST /record
  ▼
Parent Service
  │
  │ Convert JSON → Proto
  ▼
gRPC Client
  │
  │ HTTP/2 Binary Request
  ▼
Record Service
  │
  │ Business Logic
  ▼
Database
```

The response flows back through the same layers.

---

# Project Structure

```
spring-boot-grpc-playground
│
├── spring-boot-grpc-parent
│
├── spring-boot-grpc-service-a
│
├── spring-boot-grpc-service-b
│
└── README.md
```

---

# Module Overview

| Module                     | Description               |
| -------------------------- | ------------------------- |
| spring-boot-grpc-parent    | REST orchestrator service |
| spring-boot-grpc-service-a | User microservice         |
| spring-boot-grpc-service-b | Record microservice       |

---

# Parent Orchestrator Service

Responsible for:

* Accepting REST requests
* Converting JSON → Protobuf
* Calling downstream gRPC services
* Converting responses back to JSON

### Example endpoints

| Method | Endpoint              | Description          |
| ------ | --------------------- | -------------------- |
| POST   | `/user`               | Create user          |
| GET    | `/user/{id}`          | Get user             |
| PUT    | `/user/{id}`          | Update user          |
| DELETE | `/user/{id}`          | Delete user          |
| GET    | `/record?userId=`     | Get records for user |
| POST   | `/record`             | Create record        |
| PUT    | `/record/{id}`        | Update record        |
| DELETE | `/record/{id}`        | Delete record        |
| POST   | `/record/{id}/like`   | Like record          |
| POST   | `/record/{id}/unlike` | Unlike record        |

---

# User Service

Handles all **user operations**.

### gRPC API

| Method     | Description       |
| ---------- | ----------------- |
| GetUser    | Fetch single user |
| GetUsers   | Fetch all users   |
| CreateUser | Create user       |
| UpdateUser | Update user       |
| DeleteUser | Delete user       |

---

# Record Service

Handles **records belonging to users**.

### gRPC API

| Method         | Description          |
| -------------- | -------------------- |
| GetRecord      | Get record           |
| GetUserRecords | Get records for user |
| CreateRecord   | Create record        |
| UpdateRecord   | Update record        |
| DeleteRecord   | Delete record        |
| LikeRecord     | Like a record        |
| UnlikeRecord   | Remove like          |

---

# Protobuf Example

```proto
message Record {
  string id = 1;
  string title = 2;
  string description = 3;
  string userId = 4;
}
```

Protobuf ensures:

* Compact payload
* Strong typing
* Version compatibility

---

# Service Communication

| Communication       | Protocol        |
| ------------------- | --------------- |
| Client → Parent     | REST            |
| Parent → Services   | gRPC            |
| Services → Database | JPA / Hibernate |

---

# Running the System

Start services in this order.

### 1. Start User Service

```
cd spring-boot-grpc-service-a
mvn spring-boot:run
```

Port:

```
4100
```

---

### 2. Start Record Service

```
cd spring-boot-grpc-service-b
mvn spring-boot:run
```

Port:

```
4300
```

---

### 3. Start Parent Service

```
cd spring-boot-grpc-parent
mvn spring-boot:run
```

Port:

```
5000
```

---

# Testing

## Postman

A ready Postman collection is included.

Test workflow:

```
Create User
Create Record
Like Record
Unlike Record
Get Records
Delete Record
Delete User
```

---

# Load Testing

The project includes **k6 scripts**.

Run:

```
k6 run load-test.js
```

Example output:

```
http_reqs...........: 14k
avg latency.........: 4ms
vus.................: 50
```
---

# Key Concepts Demonstrated

* Distributed architecture
* API gateway pattern
* REST → gRPC translation
* Protobuf contracts
* Microservice separation
* Load testing

---

# Technology Stack

| Technology       | Purpose                |
| ---------------- | ---------------------- |
| Spring Boot      | Application framework  |
| gRPC             | Internal communication |
| Protocol Buffers | Serialization          |
| Hibernate        | ORM                    |
| PostgreSQL       | Database               |
| k6               | Load testing           |
| Postman          | API testing            |

---

# Learning Outcomes

By exploring this project you will understand:

* How **gRPC works internally**
* How microservices communicate efficiently
* How to design **API gateway / orchestrator patterns**
* How to integrate **REST and gRPC**
* How to simulate production-like environments
