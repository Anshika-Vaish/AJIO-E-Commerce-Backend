# AJIO-E-Commerce-Backend

A production-style **e-commerce backend application** built with Java and Spring Boot, implementing secure REST APIs for authentication, product management, cart management, checkout, orders, payments, inventory, address management, search, filtering, and pagination.

The application follows a layered backend architecture and integrates **Spring Security with JWT authentication, MySQL with Spring Data JPA/Hibernate, Redis caching, Docker, Kubernetes, and OpenAPI/Swagger documentation**.

---

## 🚀 Key Features

* 🔐 User registration and authentication
* 🛡️ JWT-based authentication and authorization
* 👤 Role-based access control
* 📦 Product CRUD operations
* 🔎 Product search, filtering and pagination
* 🛒 Shopping cart management
* 📍 Address management
* 🧾 Checkout and order processing
* 💳 Mock payment processing
* 📊 Inventory management
* ⚡ Redis caching
* 📧 Email notifications
* 🗄️ MySQL persistence using Spring Data JPA/Hibernate
* 📚 REST API documentation with Swagger/OpenAPI
* 🧪 Unit testing using JUnit 5 and Mockito
* 🐳 Docker and Docker Compose support
* ☸️ Kubernetes deployment configuration
* 💾 Kubernetes Persistent Volume for database storage
* 🔧 Externalized configuration using environment variables, ConfigMaps and Secrets

---

## 🏗️ Architecture

The application follows a layered architecture:

```text
                    ┌─────────────────────┐
                    │      Client         │
                    │  Swagger / REST API │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │     Controller      │
                    │  REST API Layer     │
                    └──────────┬──────────┘
                               │
                               ▼
                    ┌─────────────────────┐
                    │       Service       │
                    │ Business Logic      │
                    └──────────┬──────────┘
                               │
                    ┌──────────┴──────────┐
                    ▼                     ▼
          ┌──────────────────┐   ┌──────────────────┐
          │   Repository     │   │      Redis       │
          │ Spring Data JPA  │   │      Cache       │
          └────────┬─────────┘   └──────────────────┘
                   │
                   ▼
          ┌──────────────────┐
          │      MySQL       │
          │    Database      │
          └──────────────────┘
```

### Application layers

* **Controller** — Handles HTTP requests and responses.
* **Service** — Contains business logic and transaction processing.
* **Repository** — Handles database persistence through Spring Data JPA.
* **Entity** — Represents database models.
* **DTO** — Separates API request/response models from persistence entities.
* **Exception Handling** — Centralized application exception handling.
* **Validation** — Request validation using Jakarta Bean Validation.
* **Security** — JWT authentication and authorization through Spring Security.

---

## 🛠️ Technology Stack

| Category         | Technology                                           |
| ---------------- | ---------------------------------------------------- |
| Language         | Java                                                 |
| Framework        | Spring Boot                                          |
| Security         | Spring Security, JWT                                 |
| ORM              | Hibernate / Spring Data JPA                          |
| Database         | MySQL                                                |
| Cache            | Redis                                                |
| API              | REST                                                 |
| Documentation    | Swagger / OpenAPI                                    |
| Testing          | JUnit 5, Mockito                                     |
| Build Tool       | Maven                                                |
| Containerization | Docker                                               |
| Orchestration    | Kubernetes                                           |
| Deployment       | AWS EC2                                              |
| Configuration    | Environment Variables, ConfigMap, Kubernetes Secrets |

---

## 📦 Application Modules

### Authentication

Provides user authentication and authorization using:

* User registration
* Login
* Password handling
* JWT generation
* JWT validation
* Protected REST endpoints
* Role-based authorization

### Product Management

Supports:

* Create product
* Get product
* Update product
* Delete product
* Product search
* Filtering
* Pagination

### Cart Management

Supports adding and managing products in a user's shopping cart.

### Address Management

Allows users to manage delivery addresses used during checkout and order processing.

### Checkout

Handles the transition from cart to order by validating the cart, address and inventory information.

### Order Management

Supports order creation and order retrieval with order and item information.

### Payment

Includes a mock payment flow for demonstrating payment processing within the e-commerce workflow.

### Inventory

Maintains product inventory and supports inventory validation and updates during order processing.

### Redis Caching

Redis is used as an in-memory caching layer to reduce repeated database access for frequently requested data.

### Email Notifications

Spring Mail is integrated for application email notifications.

---

## 🔐 Security

The application uses **Spring Security and JWT** for stateless authentication.

Typical request flow:

```text
Client
   │
   │ Login
   ▼
Authentication API
   │
   ▼
JWT Token
   │
   │ Authorization: Bearer <token>
   ▼
Spring Security Filter
   │
   ▼
Protected Controller
   │
   ▼
Service
```

Sensitive configuration is externalized through environment variables and Kubernetes Secrets rather than being stored directly in source code.

---

## ⚡ Redis Caching

Redis is used as an in-memory cache to improve application performance and reduce unnecessary database queries.

```text
Client
  │
  ▼
Spring Boot
  │
  ├── Cache Hit ──────► Redis
  │
  └── Cache Miss ─────► MySQL
                           │
                           ▼
                         Redis
```

---

## 🐳 Docker

The application can be run using Docker Compose with:

* Spring Boot application
* MySQL
* Redis

```text
                 Docker Compose
                      │
        ┌─────────────┼─────────────┐
        ▼             ▼             ▼
   AJIO Backend     MySQL         Redis
     :8080           :3306         :6379
```

### Run with Docker Compose

Make sure Docker is installed and running.

Configure the required environment variables locally.

Then:

```bash
docker compose up --build
```

To stop the application:

```bash
docker compose down
```

To stop containers while preserving database volumes:

```bash
docker compose down
```

To remove containers and the associated database volume:

```bash
docker compose down -v
```

> Do not commit `.env` files or real credentials to the repository.

---

## ☸️ Kubernetes Deployment

The repository contains Kubernetes manifests under:

```text
kub/
```

### Kubernetes resources

```text
kub/
├── app-deployment.yml
├── app-service.yml
├── configmap.yml
├── mysql-deployment.yml
├── mysql-service.yml
├── pvc.yml
├── redis-deployment.yml
├── redis-service.yml
└── secret.yml
```

These manifests demonstrate:

* Kubernetes Deployments
* Kubernetes Services
* ConfigMaps
* Secrets
* Persistent Volume Claims
* Service discovery
* Multi-container application deployment

### Deploy

```bash
kubectl apply -f kub/
```

Check deployments:

```bash
kubectl get deployments
```

Check pods:

```bash
kubectl get pods
```

Check services:

```bash
kubectl get services
```

Check application logs:

```bash
kubectl logs <pod-name>
```

---

## 🧪 Testing

Unit tests are implemented using:

* **JUnit 5**
* **Mockito**

Testing focuses on service and controller behavior including:

* Successful operations
* Invalid requests
* Missing resources
* Exception scenarios
* Business rule validation
* Service interaction verification

Run tests with:

```bash
./mvnw test
```

On Windows:

```bash
mvnw.cmd test
```

---

## 📚 API Documentation

The application uses **Swagger/OpenAPI** for interactive API documentation.

After starting the application, Swagger UI can be accessed through the configured Swagger endpoint.

The API documentation allows developers to:

* Explore available REST endpoints
* View request/response models
* Provide JWT Bearer tokens
* Execute APIs directly
* Test validation and error responses

---

## 📁 Project Structure

```text
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── ajio/
│   │           ├── controller/
│   │           ├── service/
│   │           ├── repository/
│   │           ├── entity/
│   │           ├── dto/
│   │           ├── exception/
│   │           ├── security/
│   │           └── ...
│   │
│   └── resources/
│       ├── application.properties
│       └── application-example.properties
│
└── test/
    └── java/
│
├── kub/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

---

## ⚙️ Local Development

### Prerequisites

Install:

* Java
* Maven
* MySQL
* Redis
* Docker *(optional if using Docker Compose)*

### Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd AJIO
```

### Configure environment variables

Create a local `.env` file or configure environment variables for:

```text
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
SPRING_REDIS_HOST
SPRING_REDIS_PORT
SPRING_MAIL_USERNAME
SPRING_MAIL_PASSWORD
```

Never commit the `.env` file.

### Build

```bash
./mvnw clean package
```

On Windows:

```bash
mvnw.cmd clean package
```

### Run

```bash
./mvnw spring-boot:run
```

---

## 🔄 Request Flow Example

A typical order workflow is:

```text
User
 │
 ▼
Login
 │
 ▼
JWT Token
 │
 ▼
Browse Products
 │
 ▼
Add Product to Cart
 │
 ▼
Manage Address
 │
 ▼
Checkout
 │
 ├── Validate Cart
 ├── Validate Inventory
 ├── Create Order
 └── Process Payment
 │
 ▼
Order Created
 │
 ▼
Email Notification
```

---

## 📌 Engineering Highlights

This project demonstrates practical backend engineering concepts including:

* REST API development
* Layered architecture
* DTO-based API design
* Authentication and authorization
* JWT-based security
* Database persistence
* Transactional business operations
* Exception handling
* Request validation
* Pagination and filtering
* Caching
* Unit testing
* Containerization
* Kubernetes deployment
* Externalized configuration
* Persistent storage
* API documentation

---

## 🔮 Future Improvements

Potential improvements include:

* Automated CI/CD pipeline
* Production-grade payment gateway integration
* Distributed tracing
* Centralized logging
* Metrics and monitoring
* Refresh-token based authentication
* More comprehensive integration testing
* Cloud-managed database and Redis
* Horizontal autoscaling

---

## 👩‍💻 Author

**Anshika Vaish**

Backend-focused Software Engineer specializing in Java and Spring Boot development.

[GitHub](https://github.com/Anshika-Vaish)
