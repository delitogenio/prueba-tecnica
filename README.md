# Microservices Backend Technical Assessment

## Project Overview

This project implements a microservices architecture with two independent Spring Boot services that communicate via HTTP using the JSON API standard.

### Architecture

- **Products Service** (Port 8081): Manages product CRUD operations
- **Inventory Service** (Port 8082): Manages inventory with inter-service communication
- **PostgreSQL**: Separate databases per service
- **Docker Compose**: Service orchestration
- **JSON API**: Standardized API responses
- **API Key Authentication**: Inter-service security

### Technology Stack

- Java 17
- Spring Boot 3.x
- Spring Data JPA
- PostgreSQL
- Docker & Docker Compose
- JUnit 5 + Mockito
- SpringDoc OpenAPI (Swagger)
- Resilience4j

### Project Structure

```
prueba-tecnica/
├── products-service/     # Products microservice
├── inventory-service/     # Inventory microservice
├── docker-compose.yml    # Service orchestration
├── architecture-diagram.md
└── README.md
```

### Getting Started

1. **Prerequisites**
   - Java 17+
   - Maven 3.6+
   - Docker & Docker Compose
   - Git

2. **Running with Docker**
   ```bash
   docker-compose up
   ```

3. **API Documentation**
   - Products Service: http://localhost:8081/swagger-ui.html
   - Inventory Service: http://localhost:8082/swagger-ui.html

### API Endpoints

#### Products Service
- `POST /api/products` - Create product
- `GET /api/products/{id}` - Get product by ID
- `PATCH /api/products/{id}` - Update product
- `DELETE /api/products/{id}` - Delete product
- `GET /api/products` - List products with pagination

#### Inventory Service
- `GET /api/inventory/{productId}` - Get inventory + product details
- `PATCH /api/inventory/{productId}` - Update inventory quantity

### Authentication

All requests require an API key in the `X-API-Key` header.

### JSON API Format

All responses follow the JSON API specification (jsonapi.org):

```json
{
  "data": {
    "type": "products",
    "id": "1",
    "attributes": {
      "nombre": "Laptop",
      "precio": 999.99
    }
  }
}
```

### Database Choice Justification

**PostgreSQL** was chosen for:
- ACID compliance ensuring data integrity for inventory transactions
- Relational integrity between products and inventory
- Production-ready with excellent performance
- Strong support for microservices architecture with separate databases
- Robust JSON support for flexible data structures

### Development

This project follows SOLID principles and implements comprehensive testing with 60%+ code coverage.

### Testing

```bash
# Run tests for products service
cd products-service && mvn test

# Run tests for inventory service  
cd inventory-service && mvn test
```

### Contributing

1. Create feature branches from main
2. Follow conventional commit messages
3. Ensure tests pass and coverage is maintained
4. Update documentation as needed
