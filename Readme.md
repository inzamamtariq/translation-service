# Translation Service

A Spring Boot-based translation service application with JWT authentication and PostgreSQL database.

## Prerequisites

- Java 21+
- Maven 3.9+
- Docker & Docker Compose (if using Docker-based setup)
- PostgreSQL (local or remote)

---

## Running Locally Without Docker

1. **Clone the repository**

```
git clone <your-repo-url>
```

2. **Configure database connection** in `src/main/resources/application.yml`:

```yaml
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/translationdb}
    username: ${SPRING_DATASOURCE_USERNAME:postgres}
    password: ${SPRING_DATASOURCE_PASSWORD:Pakvm@2980s}
```

3. **Run the application**:

```
mvn spring-boot:run
```

4. Application will be available at: `http://localhost:8080`

---

## Running with Docker (Using Local DB)

1. **Ensure PostgreSQL is running locally** (e.g., port 5432).

2. **Update `application.properties`**:

```yaml
  datasource:
    url: ${SPRING_DATASOURCE_URL:jdbc:postgresql://localhost:5432/translationdb}
    username: ${SPRING_DATASOURCE_USERNAME:postgres}
    password: ${SPRING_DATASOURCE_PASSWORD:Pakvm@2980s}
```

3. **Build Docker image**:

```
docker build -t translation-app .
```

4. **Run container**:

```
docker run --name translation_app --network="host" translation-app
```