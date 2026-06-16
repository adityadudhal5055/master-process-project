# Part Service

Part Service is a Spring Boot REST API for managing manufacturing parts. It stores part details, the process assigned to a part, and part-specific operation quantities.

The service does not store the process hierarchy. It always reads the latest process tree from the Master Process Service.

## Main Features

- Create, read, update, and delete parts.
- Assign one Master Process to a part.
- Validate `processId` by calling the Master Process Service.
- Store operation quantity for each part and operation.
- Return the latest process tree with saved quantities merged into it.
- Use default quantity `1` when no quantity is saved for an operation.
- Swagger UI for API testing.

## Database Configuration

The service runs on port `9091` and uses MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3311/part_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

## Master Process Service

Master Process Service should run on port `9090`.

Part Service calls:

```http
GET http://localhost:9090/api/manufacturing/processes/{processId}/tree
```

Only `processId` is stored in Part Service. The hierarchy is fetched fresh whenever a part detail is requested.

## API Endpoints

### Create Part

```http
POST /parts
```

```json
{
  "partNo": "P-1001",
  "partName": "Bracket",
  "partType": "Sheet Metal",
  "partDescription": "Main mounting bracket"
}
```

### Get All Parts

```http
GET /parts
```

Returns part details without process tree.

### Get One Part

```http
GET /parts/{id}
```

Returns part details with latest process flow and quantities.

### Update Part

```http
PUT /parts/{id}
```

### Delete Part

```http
DELETE /parts/{id}
```

### Assign Process

```http
PUT /parts/{id}/process/{processId}
```

This validates the process from Master Process Service before saving.

### Add or Update Operation Quantities

```http
PUT /parts/{id}/operation-quantities
```

```json
[
  {
    "operationId": "op-001",
    "quantity": 2
  },
  {
    "operationId": "op-001-002",
    "quantity": 5
  }
]
```

## Swagger

Start the application, then open:

```text
http://localhost:9091/swagger-ui.html
```

OpenAPI JSON is available at:

```text
http://localhost:9091/api-docs
```

## Run

```bash
mvn spring-boot:run
```

Before running, make sure MySQL is running on port `3311` and Master Process Service is running on port `9090`.

## Important Behavior

If Master Process adds a new operation, Part Service shows it automatically with quantity `1`.

If Master Process deletes an operation, Part Service stops showing it automatically.

If Master Process changes parent-child order, Part Service follows the latest hierarchy and keeps saved quantities for matching `operationId` values.
