# Architecture Diagram

## Microservices Architecture Overview

This document describes the architecture of the microservices backend system consisting of two independent services: Products Service and Inventory Service.

## System Architecture

```mermaid
graph TB
    subgraph "Client Layer"
        Client[Client Applications]
        Swagger[Swagger UI]
    end
    
    subgraph "API Gateway / Load Balancer"
        LB[Load Balancer]
    end
    
    subgraph "Microservices Layer"
        PS[Products Service<br/>Port: 8081]
        IS[Inventory Service<br/>Port: 8082]
    end
    
    subgraph "Database Layer"
        PDB[(Products DB<br/>PostgreSQL<br/>Port: 5432)]
        IDB[(Inventory DB<br/>PostgreSQL<br/>Port: 5433)]
    end
    
    subgraph "Infrastructure"
        Docker[Docker Compose]
        Network[Microservices Network]
    end
    
    Client --> LB
    Swagger --> LB
    LB --> PS
    LB --> IS
    PS --> PDB
    IS --> IDB
    IS --> PS
    
    Docker --> PS
    Docker --> IS
    Docker --> PDB
    Docker --> IDB
    
    PS -.-> Network
    IS -.-> Network
    PDB -.-> Network
    IDB -.-> Network
```

## Service Communication Flow

### 1. Products Service Operations
```mermaid
sequenceDiagram
    participant Client
    participant PS as Products Service
    participant PDB as Products DB
    
    Client->>PS: POST /api/products
    PS->>PDB: Save Product
    PDB-->>PS: Product Saved
    PS-->>Client: JSON API Response
    
    Client->>PS: GET /api/products/{id}
    PS->>PDB: Find Product
    PDB-->>PS: Product Data
    PS-->>Client: JSON API Response
```

### 2. Inventory Service Operations
```mermaid
sequenceDiagram
    participant Client
    participant IS as Inventory Service
    participant PS as Products Service
    participant IDB as Inventory DB
    participant PDB as Products DB
    
    Client->>IS: GET /api/inventory/{productId}
    IS->>PS: GET /api/products/{productId}
    PS->>PDB: Find Product
    PDB-->>PS: Product Data
    PS-->>IS: JSON API Response
    IS->>IDB: Find Inventory
    IDB-->>IS: Inventory Data
    IS-->>Client: Combined JSON API Response
    
    Client->>IS: PATCH /api/inventory/{productId}
    IS->>IDB: Update Inventory
    IDB-->>IS: Inventory Updated
    IS->>IS: Emit Event (Console Log)
    IS-->>Client: JSON API Response
```

## Authentication Flow

```mermaid
sequenceDiagram
    participant Client
    participant Service as Microservice
    participant Filter as API Key Filter
    
    Client->>Service: Request with X-API-Key header
    Service->>Filter: Validate API Key
    alt Valid API Key
        Filter-->>Service: Allow Request
        Service-->>Client: Response
    else Invalid/Missing API Key
        Filter-->>Client: 401 Unauthorized
    end
```

## Database Schema

### Products Database Schema
```sql
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    precio DECIMAL(10,2) NOT NULL CHECK (precio > 0)
);
```

### Inventory Database Schema
```sql
CREATE TABLE inventory (
    id BIGSERIAL PRIMARY KEY,
    producto_id BIGINT NOT NULL UNIQUE,
    cantidad INTEGER NOT NULL CHECK (cantidad >= 0)
);
```

## Technology Stack

| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| **Runtime** | Java | 17 | Application runtime |
| **Framework** | Spring Boot | 3.2.0 | Microservice framework |
| **Database** | PostgreSQL | 15 | Data persistence |
| **Containerization** | Docker | Latest | Service containerization |
| **Orchestration** | Docker Compose | Latest | Multi-service orchestration |
| **Testing** | JUnit 5 + Mockito | Latest | Unit and integration testing |
| **Documentation** | SpringDoc OpenAPI | 2.2.0 | API documentation |
| **Resilience** | Resilience4j | 2.1.0 | Circuit breaker and retry |

## Key Design Principles

### 1. Microservices Architecture
- **Independent Services**: Each service has its own database and can be deployed independently
- **Service Boundaries**: Clear separation of concerns between products and inventory management
- **Database per Service**: Each microservice owns its data and database

### 2. JSON API Standard Compliance
- **Consistent Response Format**: All responses follow JSON API specification
- **Standardized Error Handling**: Uniform error response structure
- **Pagination Support**: Standard pagination with links and metadata

### 3. Resilience Patterns
- **Circuit Breaker**: Prevents cascade failures when Products service is unavailable
- **Retry Logic**: Automatic retry with exponential backoff for transient failures
- **Timeout Handling**: Configurable timeouts for inter-service communication
- **Fallback Mechanisms**: Graceful degradation when external services fail

### 4. Security
- **API Key Authentication**: Simple but effective authentication mechanism
- **Service-to-Service Security**: API keys for inter-service communication
- **Input Validation**: Comprehensive validation using Bean Validation

### 5. Observability
- **Health Checks**: Built-in health endpoints for monitoring
- **Structured Logging**: Consistent logging format across services
- **Event Emission**: Inventory change events for audit and monitoring

## Deployment Architecture

### Docker Compose Services
1. **products-db**: PostgreSQL database for products service
2. **inventory-db**: PostgreSQL database for inventory service  
3. **products-service**: Products microservice container
4. **inventory-service**: Inventory microservice container

### Network Configuration
- **microservices-network**: Bridge network for service communication
- **Service Discovery**: Services communicate using container names
- **Port Mapping**: External access through mapped ports

### Health Monitoring
- **Database Health Checks**: PostgreSQL readiness checks
- **Service Health Checks**: Spring Boot Actuator health endpoints
- **Startup Dependencies**: Services wait for database readiness

## Scalability Considerations

### Horizontal Scaling
- **Stateless Services**: Services can be scaled horizontally
- **Database Scaling**: Each service can scale its database independently
- **Load Balancing**: Multiple instances can be deployed behind load balancers

### Performance Optimization
- **Connection Pooling**: Database connection pooling for efficiency
- **Caching**: Potential for Redis caching layer
- **Async Processing**: Inventory events could be processed asynchronously

## Security Considerations

### Current Implementation
- **API Key Authentication**: Simple authentication mechanism
- **Input Validation**: Comprehensive validation on all inputs
- **SQL Injection Prevention**: JPA/Hibernate prevents SQL injection

### Future Enhancements
- **JWT Tokens**: More sophisticated authentication
- **OAuth2**: Industry-standard authorization
- **Rate Limiting**: API rate limiting for DoS protection
- **Encryption**: Data encryption at rest and in transit
