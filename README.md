# Learning Microservices

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Cloud Gateway
- Spring Security
- Spring Cloud Config
- Eureka Discovery Server
- Spring Data JPA
- MySQL
- Kafka
- WebClient
- OpenAPI / Swagger
- Spring Boot Actuator
- Maven

---

## Microservices

- API Gateway
- Config Server
- Discovery Server
- Employee Service
- Department Service
- Notification Service

---

## Architecture

```
                Client
                   |
                   |
           API Gateway (Spring Security)
                   |
        -------------------------------
        |             |               |
 Employee Service  Department Service  Notification Service
        |
        |
   MySQL Database
```

---

## Features

- Centralized API Gateway
- Spring Security Authentication
- Service Discovery using Eureka
- Centralized Configuration using Config Server
- REST communication using WebClient
- Event-driven communication using Kafka
- Global Exception Handling
- Validation
- Swagger API Documentation
- Health Monitoring using Actuator

---

## Project Structure

```
learning-microservices/
│
├── .gitignore
├── README.md
├── pom.xml
│
├── api-gateways/
├── config-server/
├── discovery-server/
├── employee-service/
├── department-service/
└── notification-service/
```

