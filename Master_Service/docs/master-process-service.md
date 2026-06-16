# Master Process Service

Spring Boot 3.x microservice for managing manufacturing processes and reusable operation masters.

## Technology Stack

- Java 17
- Spring Boot 3.x
- Maven
- Spring Web
- Spring Data JPA / Hibernate
- Jakarta Validation
- Lombok
- H2 database for local development
- MySQL database for runtime
- Springdoc OpenAPI / Swagger UI
- Global exception handling with `@RestControllerAdvice`

## Package Structure

```text
com.example.masterservice
|-- controller
|-- dto
|-- entity
|-- enums
|-- exception
|-- mapper
|-- repository
|-- service
|-- validation
```

## Entity Relationship Diagram

```mermaid
erDiagram
    MANUFACTURING_PROCESS ||--o{ PROCESS_OPERATION_MAPPING : contains
    OPERATION ||--o{ PROCESS_OPERATION_MAPPING : reused_by
    PROCESS_OPERATION_MAPPING ||--o{ PROCESS_OPERATION_MAPPING : parent_child

    MANUFACTURING_PROCESS {
        uuid id PK
        string process_id UK
        string process_name
        string description
        datetime created_date
        datetime modified_date
    }

    OPERATION {
        uuid id PK
        string operation_code UK
        string name
        string description
    }

    PROCESS_OPERATION_MAPPING {
        uuid id PK
        uuid process_id FK
        uuid operation_id FK
        uuid parent_operation_id FK
        int sequence_no
        string execution_type
        string dependency_type
    }
```

## Database Schema

```sql
create table manufacturing_process (
    id uuid primary key,
    process_id varchar(12) not null unique,
    process_name varchar(255) not null,
    description varchar(1000),
    created_date timestamp not null,
    modified_date timestamp not null
);

create table operation (
    id uuid primary key,
    operation_code varchar(12) not null unique,
    name varchar(255) not null,
    description varchar(1000)
);

create table process_operation_mapping (
    id uuid primary key,
    process_id uuid not null references manufacturing_process(id),
    operation_id uuid not null references operation(id),
    parent_operation_id uuid references process_operation_mapping(id),
    sequence_no int not null,
    execution_type varchar(30) not null,
    dependency_type varchar(30) not null
);
```

## API Flow

The service now follows an explicit workflow:

1. Create operation masters.
2. Create a manufacturing process.
3. Attach existing operations to the process as root operations.
4. Attach existing operations as child operations under a specific process operation node.
5. Read the process tree by process ID.

Every operation used in a process must already exist in the operation master table.

Swagger UI is available at `/swagger-ui.html`.

OpenAPI JSON is available at `/v3/api-docs`.

### Create Operation Master

`POST /api/manufacturing/operations`

```json
{
  "name": "Cutting",
  "description": "Cutting operation"
}
```

### Create Manufacturing Process

`POST /api/manufacturing/processes`

```json
{
  "name": "PRC 307 Manufacturing",
  "description": "Main manufacturing process"
}
```

### Attach Root Operation To Process

`POST /api/manufacturing/processes/process-001/operations`

```json
{
  "operationId": "op-001",
  "sequence": 1,
  "executionType": "SEQUENTIAL",
  "dependencyType": "PREVIOUS"
}
```

### Attach Child Operation

Use the parent operation node `id` from the process tree response.

`POST /api/manufacturing/processes/process-001/operations/children`

```json
{
  "parentId": "op-002",
  "childId": "op-003",
  "sequence": 1,
  "executionType": "ALL",
  "dependencyType": "CHILD"
}
```

### Get Process Tree

`GET /api/manufacturing/processes/process-001/tree`

```json
{
  "id": "process-001",
  "processName": "PRC 307 Manufacturing",
  "description": "Main manufacturing process",
  "operations": [
    {
      "id": "op-001",
      "name": "Cutting",
      "description": "Cutting operation",
      "sequenceNo": 1,
      "executionType": "SEQUENTIAL",
      "dependencyType": "PREVIOUS",
      "children": []
    }
  ]
}
```

## Validation Flow

1. Validate Jakarta bean constraints on the incoming request.
2. Walk each operation level with DFS.
3. Track sequence numbers in a `HashSet` for each parent level.
4. Track operation keys in a `HashSet` for each parent level.
5. Track the current hierarchy path in a `HashSet` to detect self references and indirect cycles.
6. Persist the process and mappings inside one transaction only after validation passes.

## Error Format

```json
{
  "timestamp": "2026-06-04T12:00:00",
  "status": 400,
  "message": "Circular dependency detected. Operation A already exists in hierarchy path.",
  "path": "/api/manufacturing/processes/process-001/operations"
}
```

## Implementation Notes

- Process IDs are generated as `process-001`, `process-002`, and so on.
- Operation codes are generated as `op-001`, `op-002`, and so on.
- Operations are reusable masters and must be attached to processes by operation ID.
- Process tree nodes include an `id`; use this value as `parentId` when attaching child operations.
- The mapping table owns hierarchy using `parent_operation_id`, so the model supports unlimited child depth.
- `ExecutionType` values are `SEQUENTIAL`, `ANY`, and `ALL`.
- `DependencyType` values are `PREVIOUS` and `CHILD`.
