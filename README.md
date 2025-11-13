# Multi-Tenant Microservices Architecture

A scalable, cloud-native microservices architecture with multi-tenancy support, designed for a dealership management system.

## 🚀 Overview

This project implements a multi-tenant microservices architecture using Spring Boot and Spring Cloud. It's designed to serve multiple dealerships (tenants) from a single application instance while keeping their data isolated and secure.

## 🌟 Features

- **Multi-tenancy** - Isolated data and configuration per tenant
- **API Gateway** - Single entry point with intelligent routing
- **Service Discovery** - Dynamic service registration and discovery
- **JWT Authentication** - Secure API access with JWT tokens
- **Audit Logging** - Comprehensive activity tracking
- **Monitoring** - Health checks and metrics
- **Scalability** - Horizontally scalable services

## 🏗️ System Architecture

```
┌───────────────────────────────────────────────────────────────────────────┐
│                            Client Applications                            │
└───────────────────────────────┬───────────────────────────────────────────┘
                                │
┌───────────────────────────────▼───────────────────────────────────────────┐
│                          API Gateway (Port 8080)                          │
│  - Request Routing                                                       │
│  - Tenant Isolation                                                      │
│  - Authentication                                                       │
└───────────────┬───────────────────────────────┬───────────────────────────┘
                │                               │
┌───────────────▼─────────────┐ ┌──────────────▼───────────────────────────┐
│   Inventory Service         │ │             Payment Service              │
│   (Port 8085)              │ │             (Port 8088)                  │
│   - Vehicle Management     │ │             - Payment Processing         │
│   - Dealer Management      │ │             - Billing                    │
└────────────────────────────┘ └──────────────────────────────────────────┘
```

## 🛠️ Services

### 1. API Gateway
- **Port**: 8080
- **Responsibility**: Entry point for all client requests, request routing, and tenant isolation
- **Tech**: Spring Cloud Gateway, WebFlux

### 2. Inventory Service
- **Port**: 8085
- **Responsibility**: Manages vehicle inventory and dealer information
- **Tech**: Spring Boot, Spring Data JPA, H2 Database

### 3. Payment Service
- **Port**: 8088
- **Responsibility**: Handles payment processing and billing
- **Tech**: Spring Boot, Spring Data JPA

## 🚀 Getting Started

### Prerequisites
- Java 17 or later
- Maven 3.6.3 or later
- Git

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd multi-tenant-service
   ```

2. **Build all services**
   ```bash
   mvn clean install
   ```

3. **Start services**
   Start each service in separate terminals:
   ```bash
   # Terminal 1 - API Gateway
   cd api-gateway
   mvn spring-boot:run
   
   # Terminal 2 - Inventory Service
   cd ../inventory-service
   mvn spring-boot:run
   
   # Terminal 3 - Payment Service
   cd ../payment-service
   mvn spring-boot:run
   ```

## 🔒 Authentication

All API requests require:
- `X-Tenant-Id` header with a valid tenant identifier
- `Authorization: Bearer <token>` header for authenticated endpoints

### Default Users
- **Admin User**: `globaladmin` / `password` (GLOBAL_ADMIN role)
- **Regular User**: `regularuser` / `password` (USER role)

## 🌐 API Documentation

Once services are running, access the following:
- **API Gateway**: http://localhost:8080
- **Inventory Service API**: http://localhost:8085
- **Payment Service API**: http://localhost:8088
- **H2 Console (Inventory)**: http://localhost:8085/h2-console

## 🛡️ Security

- JWT-based authentication
- Role-based access control (RBAC)
- Tenant isolation at the data access layer
- CSRF protection
- Secure password storage with BCrypt

## 📊 Monitoring

Each service exposes Actuator endpoints:
- Health: `/actuator/health`
- Info: `/actuator/info`
- Metrics: `/actuator/metrics`

## 🧪 Testing

Run tests for all services:
```bash
mvn test
```

## 🚀 Deployment

### Building for Production
```bash
mvn clean package -DskipTests
```

### Running in Production
```bash
# For each service
java -jar target/<service-name>-0.0.1-SNAPSHOT.jar
```

## 📦 Dependencies

- **Spring Boot**: 3.2.5
- **Spring Cloud**: 2023.0.3
- **Java**: 17
- **Maven**: 3.6.3+

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 👤 Author

👋 Chester Javier  
📧 chesterjavier03@gmail.com  
🌐 [https://chesterjavier03.vercel.app/](https://chesterjavier03.vercel.app/)

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

<div align="center">
  Made with ❤️ by Chester Javier
</div>
