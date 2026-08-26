# Learning Microservices

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Cloud
- Spring Cloud Gateway
- Spring Security
- Spring Cloud Config
- Eureka Discovery Server
- Spring Data JPA
- MySQL
- Apache Kafka
- WebClient
- OpenFeign
- Resilience4j
- Circuit Breaker
- Retry
- Timeout
- Fallback
- OpenAPI / Swagger
- Spring Boot Actuator
- Maven

---

## Microservices

### Infrastructure Services

- API Gateway
- Config Server
- Discovery Server

### Business Services

- Employee Service
- Department Service
- Project Service
- Task Service
- Notification Service

---

## Architecture

```
                         Client
                           |
                           v
                +----------------------+
                |      API Gateway      |
                |  Spring Security/JWT  |
                +----------+-----------+
                           |
                           v
                 +--------------------+
                 | Eureka Discovery   |
                 |      Server        |
                 +---------+----------+
                           |
          +----------------+----------------+
          |                |                |
          v                v                v
   Employee Service  Department Service  Project Service
                                             |
                                             |
                                      OpenFeign Client
                                             |
                                             v
                                      Task Service
                                             |
                                      Resilience4j
                                  +----------+----------+
                                  |          |          |
                                Retry   Circuit Breaker Timeout
                                  |          |          |
                                  +----------+----------+
                                             |
                                          Fallback


                Config Server
                     |
        +------------+-------------+
        |            |             |
   Employee      Department     Project
   Config         Config         Config
                               
                     |
                   Task
                  Config


Employee Service
       |
       v
     Kafka
       |
       v
Notification Service
```

---

## Features

- Centralized API Gateway
- Spring Security Authentication
- Service Discovery using Eureka
- Centralized Configuration using Config Server
- REST communication using WebClient
- Declarative REST communication using OpenFeign
- OpenFeign fallback 
- Resilience4j Circuit Breaker 
- Resilience4j Retry 
- Resilience4j Timeout 
- Resilience4j Fallback
- Event-driven communication using Kafka
- Global Exception Handling
- Request validation
- DTO-based API design
- Swagger/OpenAPI documentation
- Health monitoring using Spring Boot Actuator
- MySQL database integration 
- Spring Data JPA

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
│
├── config-server/
│   └── src/main/resources/configurations/
│
├── discovery-server/
│
├── employee-service/
│
├── department-service/
│
├── notification-service/
│
├── project-service/
│
└── task-service/
```

