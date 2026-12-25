# Connectra
A scalable professional networking platform built using Java, Spring Boot, Kafka, Elasticsearch and Redis.

## 🏗️ System Architecture

```text
                 Client
                   |
                   ▼
          ┌──────────────────┐
          │   API Gateway    │
          │ JWT + Rate Limit │
          │     :8080        │
          └────────┬─────────┘
                   |
       ┌───────────┼───────────┬───────────┬───────────┐
       ▼           ▼           ▼           ▼           ▼
   ┌────────┐  ┌────────┐  ┌────────┐  ┌────────┐  ┌────────────┐
   │  User  │  │  Post  │  │  Feed  │  │ Search │  │Notification│
   │Service │  │Service │  │Service │  │Service │  │  Service   │
   │ :8081  │  │ :8082  │  │ :8083  │  │ :8084  │  │   :8085    │
   └───┬────┘  └───┬────┘  └───┬────┘  └───┬────┘  └─────┬──────┘
       │           │           │           │              │
     MySQL       MySQL       Redis    Elasticsearch      Kafka
       │           │           │       (Search)        Consumers
      JWT        AWS S3      Cache
```


## 🛠️ Tech Stack

| Technology | Purpose |
|:---|:---|
| **Spring Boot 3.2** | Backend framework |
| **Apache Kafka** | Event-driven communication |
| **Elasticsearch 8.x** | Full-text search |
| **Redis** | Feed caching |
| **MySQL** | Persistent storage |
| **AWS S3** | Media storage |
| **JWT + BCrypt** | Authentication |
| **Spring Cloud Gateway** | API Gateway |
| **Docker + Docker Compose** | Containerization |
| **OpenFeign** | Service-to-service communication |



## 🗄️ Services & Ports

| Service | Port | Database / Storage |
|:---|:---:|:---|
| **API Gateway** | `8080` | Redis (Rate Limiting) |
| **User Service** | `8081` | MySQL |
| **Post Service** | `8082` | MySQL + AWS S3 |
| **Feed Service** | `8083` | Redis |
| **Search Service** | `8084` | Elasticsearch |
| **Notification Service** | `8085` | Stateless |


