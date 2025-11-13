# Inventory Service

A Spring Boot microservice for managing vehicle inventory with multi-tenancy support.

## Features

- **Multi-tenancy** - Supports multiple tenants with data isolation
- **JWT Authentication** - Secure API endpoints with JWT tokens
- **RESTful API** - Standard REST endpoints for inventory management
- **H2 Database** - In-memory database for development with web console
- **Actuator** - Production-ready features for monitoring and management
- **Audit Logging** - Automatic tracking of created/updated records

## Tech Stack

- **Java 17**
- **Spring Boot 3.5.7**
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data access
- **H2 Database** - In-memory database
- **Lombok** - Boilerplate reduction
- **Maven** - Dependency management

## Prerequisites

- Java 17 or later
- Maven 3.6.3 or later

## Getting Started

### Local Development

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd inventory-service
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
   - API Base URL: `http://localhost:8085/api`
   - H2 Console: `http://localhost:8085/h2-console`
     - JDBC URL: `jdbc:h2:mem:testdb`
     - Username: `sa`
     - Password: (leave empty)

## API Endpoints

### Admin Endpoints (Requires GLOBAL_ADMIN role)
- `GET /api/admin/countBySubscription` - Get dealer counts by subscription type

### Authentication

All endpoints (except H2 console) require JWT authentication. Include the following headers in your requests:
- `Authorization: Bearer <your-jwt-token>`
- `X-Tenant-Id: <tenant-id>`

## Security

### Default Users
- **Admin User**
  - Username: `globaladmin`
  - Password: `password`
  - Role: `GLOBAL_ADMIN`

- **Regular User**
  - Username: `regularuser`
  - Password: `password`
  - Role: `USER`

## Database

The application uses H2 in-memory database for development. The database schema is automatically created/updated on application startup.

### Schema Updates
- The database schema is automatically managed by Hibernate with `spring.jpa.hibernate.ddl-auto=update`
- For production, consider using a proper database migration tool like Flyway or Liquibase

## Auditing

The service automatically tracks:
- `createdBy` - Username who created the record
- `createdAt` - Timestamp when the record was created
- `updatedBy` - Username who last updated the record
- `updatedAt` - Timestamp when the record was last updated

## Monitoring

Spring Boot Actuator is enabled for monitoring:
- Health: `http://localhost:8085/actuator/health`
- Info: `http://localhost:8085/actuator/info`
- Metrics: `http://localhost:8085/actuator/metrics`

## Building for Production

1. Build the JAR file:
   ```bash
   ./mvnw clean package -DskipTests
   ```

2. Run the application:
   ```bash
   java -jar target/inventory-service-0.0.1-SNAPSHOT.jar
   ```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `SERVER_PORT` | Server port | 8085 |
| `SPRING_DATASOURCE_URL` | Database URL | jdbc:h2:mem:testdb |
| `SPRING_DATASOURCE_USERNAME` | Database username | sa |
| `SPRING_DATASOURCE_PASSWORD` | Database password | (empty) |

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
