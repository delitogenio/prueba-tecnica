# API Usage Examples

This document provides comprehensive examples for using the microservices APIs.

## Authentication

All API requests require an API key in the `X-API-Key` header:

- **Products Service**: `products-api-key-123`
- **Inventory Service**: `inventory-api-key-123`

## Products Service API

### 1. Create a Product

**Request:**
```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -H "X-API-Key: products-api-key-123" \
  -d '{
    "nombre": "Gaming Laptop",
    "precio": 1299.99
  }'
```

**Response:**
```json
{
  "data": {
    "type": "products",
    "id": "1",
    "attributes": {
      "nombre": "Gaming Laptop",
      "precio": 1299.99
    }
  },
  "links": {
    "self": "/api/products/1"
  }
}
```

### 2. Get Product by ID

**Request:**
```bash
curl -X GET http://localhost:8081/api/products/1 \
  -H "X-API-Key: products-api-key-123"
```

**Response:**
```json
{
  "data": {
    "type": "products",
    "id": "1",
    "attributes": {
      "nombre": "Gaming Laptop",
      "precio": 1299.99
    }
  },
  "links": {
    "self": "/api/products/1"
  }
}
```

### 3. Update Product

**Request:**
```bash
curl -X PATCH http://localhost:8081/api/products/1 \
  -H "Content-Type: application/json" \
  -H "X-API-Key: products-api-key-123" \
  -d '{
    "nombre": "Updated Gaming Laptop",
    "precio": 1199.99
  }'
```

**Response:**
```json
{
  "data": {
    "type": "products",
    "id": "1",
    "attributes": {
      "nombre": "Updated Gaming Laptop",
      "precio": 1199.99
    }
  },
  "links": {
    "self": "/api/products/1"
  }
```

### 4. Partial Update Product

**Request:**
```bash
curl -X PATCH http://localhost:8081/api/products/1 \
  -H "Content-Type: application/json" \
  -H "X-API-Key: products-api-key-123" \
  -d '{
    "precio": 1099.99
  }'
```

**Response:**
```json
{
  "data": {
    "type": "products",
    "id": "1",
    "attributes": {
      "nombre": "Updated Gaming Laptop",
      "precio": 1099.99
    }
  },
  "links": {
    "self": "/api/products/1"
  }
}
```

### 5. Delete Product

**Request:**
```bash
curl -X DELETE http://localhost:8081/api/products/1 \
  -H "X-API-Key: products-api-key-123"
```

**Response:**
```
HTTP/1.1 204 No Content
```

### 6. List Products with Pagination

**Request:**
```bash
curl -X GET "http://localhost:8081/api/products?page[number]=0&page[size]=5" \
  -H "X-API-Key: products-api-key-123"
```

**Response:**
```json
{
  "data": [
    {
      "type": "products",
      "id": "1",
      "attributes": {
        "nombre": "Gaming Laptop",
        "precio": 1099.99
      }
    },
    {
      "type": "products",
      "id": "2",
      "attributes": {
        "nombre": "Wireless Mouse",
        "precio": 29.99
      }
    }
  ],
  "links": {
    "self": "/api/products?page[number]=0&page[size]=5",
    "first": "/api/products?page[number]=0&page[size]=5",
    "last": "/api/products?page[number]=1&page[size]=5",
    "next": "/api/products?page[number]=1&page[size]=5"
  },
  "meta": {
    "total": 7,
    "page": 0,
    "size": 5,
    "totalPages": 2
  }
}
```

## Inventory Service API

### 1. Get Inventory with Product Details

**Request:**
```bash
curl -X GET http://localhost:8082/api/inventory/1 \
  -H "X-API-Key: inventory-api-key-123"
```

**Response:**
```json
{
  "data": {
    "type": "inventory",
    "id": "1",
    "attributes": {
      "producto_id": 1,
      "cantidad": 50,
      "producto_nombre": "Gaming Laptop",
      "producto_precio": 1099.99
    }
  },
  "links": {
    "self": "/api/inventory/1"
  }
}
```

### 2. Update Inventory Quantity

**Request:**
```bash
curl -X PATCH http://localhost:8082/api/inventory/1 \
  -H "Content-Type: application/json" \
  -H "X-API-Key: inventory-api-key-123" \
  -d '{
    "cantidad": 75
  }'
```

**Response:**
```json
{
  "data": {
    "type": "inventory",
    "id": "1",
    "attributes": {
      "producto_id": 1,
      "cantidad": 75
    }
  },
  "links": {
    "self": "/api/inventory/1"
  }
}
```

## Error Responses

### 1. Product Not Found

**Request:**
```bash
curl -X GET http://localhost:8081/api/products/999 \
  -H "X-API-Key: products-api-key-123"
```

**Response:**
```json
{
  "errors": [
    {
      "status": "404",
      "code": "NOT_FOUND",
      "title": "Resource Not Found",
      "detail": "Product not found with ID: 999"
    }
  ]
}
```

### 2. Validation Error

**Request:**
```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -H "X-API-Key: products-api-key-123" \
  -d '{
    "nombre": "",
    "precio": -10.00
  }'
```

**Response:**
```json
{
  "errors": [
    {
      "status": "400",
      "code": "VALIDATION_ERROR",
      "title": "Validation Failed",
      "detail": "Product name is required",
      "source": {
        "pointer": "/data/attributes/nombre"
      }
    },
    {
      "status": "400",
      "code": "VALIDATION_ERROR",
      "title": "Validation Failed",
      "detail": "Product price must be positive",
      "source": {
        "pointer": "/data/attributes/precio"
      }
    }
  ]
}
```

### 3. Unauthorized Access

**Request:**
```bash
curl -X GET http://localhost:8081/api/products/1
```

**Response:**
```json
{
  "error": "Missing API key"
}
```

**Status Code:** `401 Unauthorized`

### 4. Invalid API Key

**Request:**
```bash
curl -X GET http://localhost:8081/api/products/1 \
  -H "X-API-Key: invalid-key"
```

**Response:**
```json
{
  "error": "Invalid API key"
}
```

**Status Code:** `401 Unauthorized`

## Complete Workflow Example

Here's a complete workflow demonstrating the interaction between both services:

### Step 1: Create Products

```bash
# Create first product
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -H "X-API-Key: products-api-key-123" \
  -d '{
    "nombre": "Gaming Laptop",
    "precio": 1299.99
  }'

# Create second product
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -H "X-API-Key: products-api-key-123" \
  -d '{
    "nombre": "Wireless Mouse",
    "precio": 29.99
  }'
```

### Step 2: Check Inventory (will create inventory records)

```bash
# Check inventory for product 1
curl -X GET http://localhost:8082/api/inventory/1 \
  -H "X-API-Key: inventory-api-key-123"

# Check inventory for product 2
curl -X GET http://localhost:8082/api/inventory/2 \
  -H "X-API-Key: inventory-api-key-123"
```

### Step 3: Update Inventory Quantities

```bash
# Update inventory for product 1
curl -X PATCH http://localhost:8082/api/inventory/1 \
  -H "Content-Type: application/json" \
  -H "X-API-Key: inventory-api-key-123" \
  -d '{
    "cantidad": 25
  }'

# Update inventory for product 2
curl -X PATCH http://localhost:8082/api/inventory/2 \
  -H "Content-Type: application/json" \
  -H "X-API-Key: inventory-api-key-123" \
  -d '{
    "cantidad": 100
  }'
```

### Step 4: Verify Final State

```bash
# List all products
curl -X GET "http://localhost:8081/api/products?page[number]=0&page[size]=10" \
  -H "X-API-Key: products-api-key-123"

# Check inventory for both products
curl -X GET http://localhost:8082/api/inventory/1 \
  -H "X-API-Key: inventory-api-key-123"

curl -X GET http://localhost:8082/api/inventory/2 \
  -H "X-API-Key: inventory-api-key-123"
```

## Testing with Postman

### Import Collection

You can import these requests into Postman:

1. **Create Environment Variables:**
   - `base_url_products`: `http://localhost:8081`
   - `base_url_inventory`: `http://localhost:8082`
   - `api_key_products`: `products-api-key-123`
   - `api_key_inventory`: `inventory-api-key-123`

2. **Sample Postman Collection:**

```json
{
  "info": {
    "name": "Microservices API",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"
  },
  "item": [
    {
      "name": "Products Service",
      "item": [
        {
          "name": "Create Product",
          "request": {
            "method": "POST",
            "header": [
              {
                "key": "Content-Type",
                "value": "application/json"
              },
              {
                "key": "X-API-Key",
                "value": "{{api_key_products}}"
              }
            ],
            "body": {
              "mode": "raw",
              "raw": "{\n  \"nombre\": \"Test Product\",\n  \"precio\": 99.99\n}"
            },
            "url": {
              "raw": "{{base_url_products}}/api/products",
              "host": ["{{base_url_products}}"],
              "path": ["api", "products"]
            }
          }
        }
      ]
    }
  ]
}
```

## Performance Testing

### Load Testing with Apache Bench

```bash
# Test products service performance
ab -n 1000 -c 10 -H "X-API-Key: products-api-key-123" \
   http://localhost:8081/api/products

# Test inventory service performance
ab -n 1000 -c 10 -H "X-API-Key: inventory-api-key-123" \
   http://localhost:8082/api/inventory/1
```

### Monitoring Health Endpoints

```bash
# Check service health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
```
