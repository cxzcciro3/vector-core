# Vector Core

Vector Core is the main API processing component (Backend-for-Frontend / BFF) for the semantic search platform. It handles authentication, documentation management, and orchestration of semantic queries by delegating heavy AI workloads to the dedicated Python/Django `vector-ai` service.

## Architecture Description
`vector-core` sits between the user interface (`vector-ui`) and the semantic search service (`vector-ai`). 
1. **Frontend (`vector-ui`)**: Interacts exclusively with `vector-core` using JWT-based authentication.
2. **Backend (`vector-core`)**: Provides stateless secure APIs built with Spring Boot. It uses PostgreSQL to persist user information, metadata for documents, and search history.
3. **AI Service (`vector-ai`)**: An internal service (not exposed to the UI) that receives document indices and search queries directly from `vector-core`.

### Restrictions
- `vector-core` does **not** process heavy AI workloads.
- It does **not** query identical vector databases natively. 
- It acts merely as an orchestrator and validator.

## How to Run Locally

### Prerequisites
- Java 21+
- Maven 3.8+
- PostgreSQL database available at `localhost:5432` with user `postgres` and password `postgres` (or adjust `application.yml`).
- [Optional but required for full flow] `vector-ai` Django service running locally on `http://localhost:8000`.

### Build Instructions
Run the following command to install dependencies and build the application:
```bash
./mvnw clean install
```

### Starting the Application
You can start the Spring Boot application using the default Maven wrapper:
```bash
./mvnw spring-boot:run
```
By default, the application starts on port `8080`.

## Environment Variables
- `vector.ai.base-url`: The base URL pointing to the Django service. Defaults to `http://localhost:8000`.
- `spring.datasource.url`: The JDBC PostgreSQL URL.
- `spring.datasource.username` / `spring.datasource.password`: DB Credentials.
- `jwt.secret` / `jwt.expiration`: Tokens config to manage session duration and signature.

## Available Endpoints

### Authentication (`/api/v1/auth`)
- `POST /api/v1/auth/register` - Registers a new user. Expects `email` and `password`.
- `POST /api/v1/auth/login` - Authenticates user and returns JWT.
- `POST /api/v1/auth/refresh` - Refresh token operation.
- `GET /api/v1/auth/me` - Validates the active user.
- `POST /api/v1/auth/logout` - Endpoint reserved for custom token blacklisting logic (stateless currently).

### Documents (`/api/v1/documents`)
- `POST /api/v1/documents` - Upload multipart form-data (`file`).
- `GET /api/v1/documents` - List user uploaded documents.
- `GET /api/v1/documents/{id}` - Retrieve metadata of a specific document.
- `DELETE /api/v1/documents/{id}` - Delete a document.

### Semantic Search & History (`/api/v1/search` & `/api/v1/history`)
- `POST /api/v1/search` - Request semantic search by querying AI. Ex: `{"query": "...", "topK": 10}`
- `GET /api/v1/history` - Retrieve previously queried keywords and filters.
- `GET /api/v1/history/{id}` - Specific details about a query history entry.

## Internal Integrations

### Integration with `vector-ui`
The frontend must use JWT in the `Authorization: Bearer <token>` header for all authenticated routes. The UI cannot access `vector-ai` directly.

### Integration with `vector-ai`
The Spring backend sends HTTP requests using `WebClient` to index documents and perform searches. The endpoint contract dictates the payloads:
- Indexing Payload: `{ "documentId": "...", "text": "..." }`
- Search Payload: `{ "query": "...", "topK": 10 }`

---
*Created as part of a portfolio project emphasizing architectural cleanly separated concerns.*
