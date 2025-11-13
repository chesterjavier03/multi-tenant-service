# API Gateway

A Spring Cloud Gateway implementation that serves as the single entry point for all client requests in the multi-tenant microservices architecture.

## Features

- **Request Routing** - Routes requests to appropriate microservices based on path patterns
- **Tenant Isolation** - Enforces tenant context through `X-Tenant-Id` header
- **Service Discovery** - Integrates with service discovery (if configured)
- **Load Balancing** - Client-side load balancing for microservices
- **Actuator Endpoints** - Provides health checks and metrics
- **Centralized CORS** - Handles Cross-Origin Resource Sharing at the gateway level

## Tech Stack

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Cloud Gateway** - API Gateway implementation
- **Spring Cloud LoadBalancer** - Client-side load balancing
- **Micrometer & Prometheus** - Application metrics
- **Maven** - Dependency management

## Prerequisites

- Java 17 or later
- Maven 3.6.3 or later
- Running instances of dependent services (inventory-service, payment-service)

## Getting Started

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd api-gateway
   ```

2. **Build the application**
   ```bash
   ./mvnw clean install
   ```

3. **Run the application**
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Access the application**
   - Gateway URL: `http://localhost:8080`
   - Actuator: `http://localhost:8080/actuator`

## API Endpoints

The gateway routes requests to different services based on the path:

### Inventory Service
- `GET /api/dealers/**` - Dealer management
- `GET /api/vehicles/**` - Vehicle inventory
- `GET /api/admin/**` - Admin operations

### Payment Service
- `POST /api/payment/**` - Payment processing

## Request Headers

All requests must include:
- `X-Tenant-Id` - Identifier for the tenant (required)
- `Authorization` - JWT token for authenticated endpoints (if security is enabled)

## Configuration

### application.yml

```yaml
server:
  port: 8080

spring:
  cloud:
    gateway:
      routes:
        - id: inventory-vehicles
          uri: http://localhost:8085
          predicates:
            - Path=/api/{segment:dealers|vehicles|admin}/**
        - id: payment-service
          uri: http://localhost:8088
          predicates:
            - Path=/api/payment/**
```

## Tenant Filter

The gateway enforces the presence of the `X-Tenant-Id` header for all requests. If the header is missing or empty, the gateway returns a 400 Bad Request response.

## Monitoring

Spring Boot Actuator is enabled with the following endpoints:
- Health: `http://localhost:8080/actuator/health`
- Gateway Routes: `http://localhost:8080/actuator/gateway/routes`
- Metrics: `http://localhost:8080/actuator/metrics`

## Building for Production

1. Build the JAR file:
   ```bash
   ./mvnw clean package -DskipTests
   ```

2. Run the application:
   ```bash
   java -jar target/api-gateway-0.0.1-SNAPSHOT.jar
   ```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Gateway server port | 8080 |
| `SPRING_CLOUD_GATEWAY_ROUTES` | Route configurations | See application.yml |
| `MANAGEMENT_ENDPOINTS_WEB_EXPOSURE_INCLUDE` | Actuator endpoints to expose | gateway,health,info |

## Development

### Adding a New Route

To add a new route to the gateway:

1. Add a new route configuration in `application.yml`:
   ```yaml
   spring:
     cloud:
       gateway:
         routes:
           - id: new-service
             uri: http://localhost:8089
             predicates:
               - Path=/api/new-service/**
   ```

2. Restart the gateway service

### Custom Filters

Custom filters can be added by implementing the `GlobalFilter` interface. See `TenantHeaderFilter` for an example.

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## Author

👋 Chester Javier <br />
chesterjavier03@gmail.com <br />
[https://chesterjavier03.vercel.app/](https://chesterjavier03.vercel.app/)<br />

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
