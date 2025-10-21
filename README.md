# Microservices Backend Technical Assessment

## Project Overview

This project implements a microservices architecture with two independent Spring Boot services that communicate via HTTP using the JSON API standard. The system demonstrates modern microservices patterns including service-to-service communication, resilience patterns, comprehensive testing, and containerization.

### Architecture

- **Products Service** (Port 8081): Manages product CRUD operations
- **Inventory Service** (Port 8082): Manages inventory with inter-service communication
- **PostgreSQL**: Separate databases per service (microservices pattern)
- **Docker Compose**: Service orchestration and containerization
- **JSON API**: Standardized API responses following jsonapi.org specification
- **API Key Authentication**: Inter-service security

### Technology Stack

- **Java 17** with **Spring Boot 3.x**
- **Spring Data JPA** with **PostgreSQL**
- **Docker & Docker Compose** for containerization
- **JUnit 5 + Mockito** for comprehensive testing
- **SpringDoc OpenAPI (Swagger)** for API documentation
- **Resilience4j** for circuit breaker and retry patterns
- **Maven** for dependency management

### Project Structure

```
prueba-tecnica/
├── products-service/          # Products microservice
│   ├── src/main/java/com/prueba/products/
│   │   ├── controller/        # REST controllers
│   │   ├── service/           # Business logic
│   │   ├── repository/        # Data access layer
│   │   ├── model/             # Entity models
│   │   ├── dto/               # Data transfer objects
│   │   ├── config/            # Configuration classes
│   │   └── exception/         # Exception handling
│   ├── src/test/java/         # Test classes
│   ├── Dockerfile             # Container definition
│   └── pom.xml               # Maven configuration
├── inventory-service/          # Inventory microservice
│   ├── src/main/java/com/prueba/inventory/
│   │   ├── controller/        # REST controllers
│   │   ├── service/           # Business logic
│   │   ├── repository/        # Data access layer
│   │   ├── model/             # Entity models
│   │   ├── dto/               # Data transfer objects
│   │   ├── config/            # Configuration classes
│   │   ├── client/            # External service clients
│   │   └── exception/         # Exception handling
│   ├── src/test/java/         # Test classes
│   ├── Dockerfile             # Container definition
│   └── pom.xml               # Maven configuration
├── docker-compose.yml         # Service orchestration
├── architecture-diagram.md     # Architecture documentation
├── env.example                # Environment variables template
└── README.md                  # This file
```

## Getting Started

### Prerequisites

- **Java 17+**
- **Maven 3.6+**
- **Docker & Docker Compose**
- **Git**

### Quick Start with Docker

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd prueba-tecnica
   ```

2. **Start all services**
   ```bash
   docker-compose up
   ```

3. **Access the services**
   - Products Service: http://localhost:8081
   - Inventory Service: http://localhost:8082
   - Products API Docs: http://localhost:8081/swagger-ui.html
   - Inventory API Docs: http://localhost:8082/swagger-ui.html

### Manual Setup (Development)

1. **Start PostgreSQL databases**
   ```bash
   docker-compose up products-db inventory-db
   ```

2. **Run Products Service**
   ```bash
   cd products-service
   mvn spring-boot:run
   ```

3. **Run Inventory Service**
   ```bash
   cd inventory-service
   mvn spring-boot:run
   ```

## API Documentation

### Products Service Endpoints

| Method | Endpoint | Description | Authentication |
|--------|----------|-------------|----------------|
| `POST` | `/api/products` | Create a new product | API Key required |
| `GET` | `/api/products/{id}` | Get product by ID | API Key required |
| `PATCH` | `/api/products/{id}` | Update product | API Key required |
| `DELETE` | `/api/products/{id}` | Delete product | API Key required |
| `GET` | `/api/products` | List products with pagination | API Key required |

### Inventory Service Endpoints

| Method | Endpoint | Description | Authentication |
|--------|----------|-------------|----------------|
| `GET` | `/api/inventory/{productId}` | Get inventory + product details | API Key required |
| `PATCH` | `/api/inventory/{productId}` | Update inventory quantity | API Key required |

### Authentication

All requests require an API key in the `X-API-Key` header:

- **Products Service**: `products-api-key-123`
- **Inventory Service**: `inventory-api-key-123`

### JSON API Format

All responses follow the JSON API specification (jsonapi.org):

#### Success Response Example
```json
{
  "data": {
    "type": "products",
    "id": "1",
    "attributes": {
      "nombre": "Laptop",
      "precio": 999.99
    }
  },
  "links": {
    "self": "/api/products/1"
  }
}
```

#### Error Response Example
```json
{
  "errors": [
    {
      "status": "404",
      "code": "NOT_FOUND",
      "title": "Resource Not Found",
      "detail": "Product not found with ID: 999",
      "source": {
        "pointer": "/data/attributes/id"
      }
    }
  ]
}
```

#### Pagination Example
```json
{
  "data": [...],
  "links": {
    "self": "/api/products?page[number]=0&page[size]=10",
    "first": "/api/products?page[number]=0&page[size]=10",
    "last": "/api/products?page[number]=2&page[size]=10",
    "next": "/api/products?page[number]=1&page[size]=10"
  },
  "meta": {
    "total": 25,
    "page": 0,
    "size": 10,
    "totalPages": 3
  }
}
```

## API Usage Examples

### Create a Product
```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -H "X-API-Key: products-api-key-123" \
  -d '{
    "nombre": "Gaming Laptop",
    "precio": 1299.99
  }'
```

### Get Product Details
```bash
curl -X GET http://localhost:8081/api/products/1 \
  -H "X-API-Key: products-api-key-123"
```

### Update Product
```bash
curl -X PATCH http://localhost:8081/api/products/1 \
  -H "Content-Type: application/json" \
  -H "X-API-Key: products-api-key-123" \
  -d '{
    "nombre": "Updated Gaming Laptop",
    "precio": 1199.99
  }'
```

### Get Inventory with Product Details
```bash
curl -X GET http://localhost:8082/api/inventory/1 \
  -H "X-API-Key: inventory-api-key-123"
```

### Update Inventory Quantity
```bash
curl -X PATCH http://localhost:8082/api/inventory/1 \
  -H "Content-Type: application/json" \
  -H "X-API-Key: inventory-api-key-123" \
  -d '{
    "cantidad": 50
  }'
```

## Database Choice Justification

**PostgreSQL** was chosen for this microservices architecture for the following reasons:

### ACID Compliance
- **Data Integrity**: Ensures inventory transactions maintain consistency
- **Reliability**: Critical for financial data like product prices and inventory quantities
- **Transaction Support**: Full ACID properties for complex operations

### Relational Integrity
- **Data Relationships**: Natural fit for product-inventory relationships
- **Referential Integrity**: Foreign key constraints ensure data consistency
- **Complex Queries**: Support for sophisticated reporting and analytics

### Production Readiness
- **Performance**: Excellent performance for both read and write operations
- **Scalability**: Proven scalability in production environments
- **Mature Ecosystem**: Rich tooling and monitoring capabilities

### Microservices Compatibility
- **Database per Service**: Each service owns its data and database
- **Independent Scaling**: Services can scale their databases independently
- **Technology Flexibility**: Different services can use different database technologies if needed

## Testing

### Running Tests

#### Products Service Tests
```bash
cd products-service
mvn test
```

#### Inventory Service Tests
```bash
cd inventory-service
mvn test
```

#### Test Coverage
- **Unit Tests**: 70%+ coverage for service and controller layers
- **Integration Tests**: Full request/response cycle testing
- **Inter-Service Communication Tests**: Mock external service calls
- **Error Scenario Testing**: Comprehensive error handling validation

### Test Categories

1. **Unit Tests**
   - Service layer business logic
   - Controller endpoint testing
   - Repository data access
   - Client communication

2. **Integration Tests**
   - Full API request/response cycles
   - Database integration
   - JSON API format compliance
   - Authentication flow

3. **Inter-Service Tests**
   - Products service client testing
   - Circuit breaker and retry mechanisms
   - Fallback behavior validation
   - Timeout and error handling

## Development

### Code Quality Standards

This project follows **SOLID principles**:

- **Single Responsibility**: Each class has one reason to change
- **Open/Closed**: Open for extension, closed for modification
- **Liskov Substitution**: Derived classes are substitutable for base classes
- **Interface Segregation**: Clients depend only on interfaces they use
- **Dependency Inversion**: Depend on abstractions, not concretions

### Git Workflow

- **main**: Integration branch for production-ready code
- **products-service**: Feature branch for products service development
- **inventory-service**: Feature branch for inventory service development
- **Descriptive Commits**: Each commit includes clear, descriptive messages

### Building the Project

```bash
# Build Products Service
cd products-service
mvn clean package

# Build Inventory Service
cd inventory-service
mvn clean package

# Build all services
mvn clean package -f products-service/pom.xml
mvn clean package -f inventory-service/pom.xml
```

## Monitoring and Observability

### Health Checks
- **Service Health**: `/actuator/health` endpoint for each service
- **Database Health**: PostgreSQL readiness checks
- **Docker Health**: Container health checks in docker-compose

### Logging
- **Structured Logging**: Consistent log format across services
- **Event Emission**: Inventory changes are logged for audit purposes
- **Error Tracking**: Comprehensive error logging with context

### Metrics
- **Spring Boot Actuator**: Built-in metrics and monitoring
- **Custom Metrics**: Business-specific metrics for inventory changes
- **Performance Monitoring**: Response time and throughput tracking

## Deployment

### Docker Compose Services

1. **products-db**: PostgreSQL database for products
2. **inventory-db**: PostgreSQL database for inventory
3. **products-service**: Products microservice
4. **inventory-service**: Inventory microservice

### Environment Variables

Copy `env.example` to `.env` and modify as needed:

```bash
cp env.example .env
```

### Production Considerations

- **Security**: Use strong API keys and consider JWT tokens
- **Scaling**: Services can be scaled horizontally
- **Monitoring**: Implement comprehensive monitoring and alerting
- **Backup**: Regular database backups and disaster recovery
- **SSL/TLS**: Enable HTTPS for production deployments

## Contributing

1. Create feature branches from main
2. Follow conventional commit messages
3. Ensure tests pass and coverage is maintained
4. Update documentation as needed
5. Submit pull requests for review

## License

This project is part of a technical assessment and is for demonstration purposes.
