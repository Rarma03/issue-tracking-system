# Part 2: ITS — Issue Tracking System (Q21–58)

---

### Microservices Architecture

**21. Why did you choose a microservices architecture instead of a monolith for this project?**

- **Independent deployability** — I can update the issue-service without redeploying user-service.
- **Technology flexibility** — each service can evolve independently (different DB, different scaling needs).
- **Fault isolation** — if issue-service crashes, user-service and project-service keep running.
- **Learning objective** — I wanted hands-on experience with distributed systems, service discovery, and inter-service communication.

A monolith would have been simpler for this scale, but the goal was to learn production-grade microservices patterns.

---

**22. Explain the role of each of your 5 services. How do they communicate?**

| Service | Port | Role |
|---------|------|------|
| **Eureka Service** | 8761 | Service registry — all services register here and discover each other by name |
| **API Gateway** | 8086 | Single entry point — routes client requests to the correct service using path-based routing + load balancing |
| **User Service** | 8081 | User registration, login (BCrypt), role management (Project Owner vs Assignee) |
| **Issue Service** | 8082 | CRUD for issues — supports types (Bug, Feature, Task, Story, Epic, Subtask), priorities, statuses, sprints |
| **Project Service** | 8083 | CRUD for projects — links to owner, manages project lifecycle, cascade deletes issues |

**Communication**: Services communicate via **synchronous REST calls through OpenFeign** clients. For example, when creating an issue, issue-service calls user-service via Feign to verify the user's role. All Feign calls go through the API Gateway (`@FeignClient(name = "api-gateway")`), which routes them to the correct service via Eureka.

---

**23. What is Netflix Eureka and why do you need a service registry?**

Eureka is a **service registry** — a phone book for microservices. Each service registers itself with Eureka on startup, providing its name, IP, and port. Other services look up this registry to find where to send requests.

**Why needed**:
- Without it, I'd hardcode URLs like `http://localhost:8081` — breaks when services move, scale, or deploy to different servers.
- With Eureka, I just use `lb://user-service` and Spring Cloud resolves it to the actual IP:port.
- Enables **load balancing** — if I run 3 instances of user-service, Eureka knows all 3 and the Gateway distributes traffic.

---

**24. How does Eureka service discovery work? What happens when a new service instance starts?**

1. Service starts → sends a **registration request** to Eureka with its app name, IP, port.
2. Eureka adds it to its registry.
3. The service sends **heartbeats** every 30 seconds to confirm it's alive.
4. Other services (or the Gateway) **fetch the registry** from Eureka to discover available instances.
5. If a service stops sending heartbeats for 90 seconds, Eureka **evicts** it from the registry.

In my config: `eureka.client.service-url.defaultZone=http://ec2-18-207-121-223.compute-1.amazonaws.com:8761/eureka/` — all services point to this Eureka URL.

---

**25. What if the Eureka server goes down — do your services still work?**

**Short-term: Yes.** Each service caches a local copy of the registry. So existing inter-service calls continue working using cached data.

**Long-term: Problems.** New services can't register, failed instances won't be evicted, and the registry becomes stale. For production, you'd run **multiple Eureka instances** (peer-aware mode) for high availability.

---

### Spring Cloud

**26. What is Spring Cloud and how did you use it in this project?**

Spring Cloud is a framework that provides tools for building distributed microservices. I used three components:

1. **Netflix Eureka** (`spring-cloud-starter-netflix-eureka-server/client`) — service discovery. All services register with Eureka and find each other by name.
2. **Spring Cloud Gateway** (`spring-cloud-starter-gateway-server-webmvc`) — single entry point that routes requests by path. Also handles CORS and load balancing.
3. **OpenFeign** (`spring-cloud-starter-openfeign`) — declarative REST clients for inter-service communication. I define an interface with annotations, and Spring Cloud handles the HTTP call + service lookup.

All services use **Spring Cloud 2025.1.0**.

---

**27. What is Spring Cloud Gateway? How is it different from Zuul or a simple reverse proxy like Nginx?**

Spring Cloud Gateway is a **Java-based API gateway** built on Spring. It routes requests, applies filters, and does load balancing.

| Feature | Spring Cloud Gateway | Zuul 1 | Nginx |
|---------|---------------------|--------|-------|
| **Runtime** | Spring Boot (Java) | Netflix (Java) | C-based |
| **Async** | Yes (reactive by default, I used MVC mode) | No (blocking) | Yes |
| **Integration** | Native with Eureka, Feign, Spring Security | Via Netflix stack | Manual config |
| **Filters** | Programmatic (Java/config) | Servlet filters | Config-based |
| **Status** | Active, recommended | Deprecated (Zuul 1) | Not Spring-native |

I chose Gateway because it integrates natively with Eureka and my Spring Boot services.

---

**28. How did you configure routing in Spring Cloud Gateway? Show an example route.**

In `application.properties`:

```properties
spring.cloud.gateway.server.webmvc.routes[0].uri = lb://user-service
spring.cloud.gateway.server.webmvc.routes[0].id = user-service
spring.cloud.gateway.server.webmvc.routes[0].predicates[0] = Path=/api/users/**
```

This means: any request matching `/api/users/**` gets forwarded to `lb://user-service`. The `lb://` prefix tells Spring Cloud to use Eureka for service lookup and load balance across instances. Similarly, `/api/issues/**` goes to issue-service and `/api/projects/**` goes to project-service.

---

**29. What is load balancing in context of your Gateway? How does `lb://user-service` work?**

`lb://` stands for **load-balanced**. When the Gateway sees `lb://user-service`:

1. It asks Eureka: "What instances of `user-service` are registered?"
2. Eureka returns a list (e.g., `192.168.1.10:8081`, `192.168.1.11:8081`).
3. The Spring Cloud LoadBalancer picks one using **round-robin** (by default).
4. The Gateway forwards the request to that instance.

I used `spring-cloud-starter-loadbalancer` in the Gateway for this. Even with a single instance, this pattern lets me scale later by just starting more instances — no config changes needed.

---

**30. What is OpenFeign? Why use it over RestTemplate or WebClient?**

OpenFeign is a **declarative REST client**. I define an interface with annotations, and Spring Cloud generates the implementation.

```java
@FeignClient(name = "api-gateway", path = "/api/issues")
public interface IssueFeign {
    @GetMapping("/assignee/{assigneeId}")
    ResponseEntity<List<IssueDto>> getIssuesByAssigneeId(@PathVariable Long assigneeId);
}
```

**vs RestTemplate**: RestTemplate requires manually building URLs, setting headers, handling responses. Feign does it all from the interface.
**vs WebClient**: WebClient is reactive/async. Feign is simpler for synchronous calls, which is what I needed.
**Bonus**: Feign integrates with Eureka — it resolves `api-gateway` to the actual URL automatically.

---

**31. How does a Feign client resolve the target service URL? What role does Eureka play here?**

1. Feign sees `@FeignClient(name = "api-gateway")`.
2. It asks the Spring Cloud LoadBalancer: "Where is `api-gateway`?"
3. LoadBalancer queries Eureka's registry for instances of `api-gateway`.
4. Eureka returns `ec2-xx.compute-1.amazonaws.com:8086`.
5. Feign sends the HTTP request to that address with the path `/api/issues/assignee/{id}`.
6. The API Gateway then routes it to the actual issue-service.

So the flow is: **Service → Feign → LoadBalancer → Eureka → Gateway → Target Service**.

---

### API Design & REST

**32. How did you design your REST API endpoints? What naming conventions did you follow?**

- Used **nouns** for resources: `/api/users`, `/api/issues`, `/api/projects`.
- **Plural** resource names.
- Nested resources where logical: `/api/projects/{projectId}/issues`.
- Action endpoints for non-CRUD operations: `/api/users/login`.
- Consistent base paths per service: all user endpoints under `/api/users`.

---

**33. What HTTP methods did you use and for what operations?**

| Method | Usage |
|--------|-------|
| `GET` | Fetch resources — `GET /api/users/{userId}`, `GET /api/issues/all-issue/{userId}` |
| `POST` | Create resources — `POST /api/users/create`, `POST /api/issues/create-issue` |
| `PUT` | Full update — `PUT /api/issues/update-issue/{issueId}` |
| `PATCH` | Partial update — `PATCH /api/issues/{issueId}/status` |
| `DELETE` | Remove — `DELETE /api/projects/{projectId}` |

---

**34. How did you handle input validation in your APIs?**

- Used **Jakarta Bean Validation** annotations on DTOs: `@NotNull`, `@NotBlank`, `@Email`, `@Size`, etc.
- Controller methods accept `@Valid @RequestBody UserDto` — Spring auto-validates and returns 400 on failure.
- Custom exception classes: `InvalidUserDataException`, `UserNotFoundException`, `AccessDeniedException`.
- **GlobalExceptionHandler** with `@RestControllerAdvice` catches exceptions and returns structured `ErrorResponseDto` with message + status code.

---

**35. What status codes do your APIs return? How do you handle error responses?**

| Code | When |
|------|------|
| `200 OK` | Successful GET, login |
| `201 Created` | Successful POST (user/issue/project creation) |
| `400 Bad Request` | Validation failure |
| `401 Unauthorized` | Authentication failed |
| `403 Forbidden` | Access denied (wrong role) |
| `404 Not Found` | Resource not found |
| `409 Conflict` | Duplicate (e.g., email already exists) |
| `500 Internal Server Error` | Unhandled exceptions |

All errors return a consistent `ErrorResponseDto`: `{ message, statusCode, timestamp }`.

---

**36. You mentioned Swagger/OpenAPI — how did you set it up? What annotations did you use?**

Added `springdoc-openapi-starter-webmvc-ui` (version 2.8.0) dependency in `pom.xml`. It auto-generates API docs at `/swagger-ui.html`.

Annotations used:
- `@Tag(name = "User", description = "User management APIs")` — on controller classes to group endpoints.
- `@Operation(summary = "Create user", description = "Creates a new user account")` — on each endpoint for descriptions.

Swagger UI provides an interactive page to test all APIs directly in the browser.

---

### Database Design

**37. Why 3 separate databases instead of a single shared database?**

This is the **database per service** pattern. Each service owns its data:
- `db_its_users` — only user-service reads/writes here.
- `db_its_issues` — only issue-service.
- `db_its_projects` — only project-service.

**Why**: 
- **Loose coupling** — services don't share tables, so schema changes in one don't break others.
- **Independent scaling** — if issues grow massive, I can scale that DB without affecting users DB.
- **Technology freedom** — one service could switch to PostgreSQL without affecting others.

---

**38. What is the "database per service" pattern? What are its pros and cons?**

Each microservice has its own private database that only it can access.

**Pros**: Loose coupling, independent deployability, can use different DB tech per service, no shared schema bottleneck.

**Cons**: 
- **Data consistency** — no cross-service transactions. If creating an issue + updating a project must be atomic, it's harder.
- **Data duplication** — services might store copies of data they need from other services.
- **Joins across services** — impossible at DB level; must do application-level joins via API calls.

---

**39. How did you handle data consistency across services without a shared database?**

Currently, I use **eventual consistency** via synchronous API calls. For example:
- When creating an issue, issue-service calls user-service to verify the creator's role. If the role check fails, the issue isn't created.
- When deleting a project, project-service calls issue-service to delete all related issues.

For stronger consistency at scale, I'd consider the **Saga pattern** (sequence of local transactions with compensating actions) or an **event-driven approach** with message queues (RabbitMQ/Kafka).

---

**40. Explain `spring.jpa.hibernate.ddl-auto=update` — would you use this in production?**

`update` tells Hibernate to: compare entity classes with the existing schema → add new columns/tables → **never** drop existing ones.

**In production: No.** Because:
- It can add columns but can't rename or delete them.
- No rollback capability — once a column is added, it stays.
- No audit trail of schema changes.

In production, I'd use **Flyway** or **Liquibase** for versioned, reviewable, rollback-capable database migrations.

---

**41. How does the custom ID generator work (starting at 100, 1000, 10000)?**

I used JPA's `@TableGenerator`:

```java
// User: starts at 100
@TableGenerator(name = "user_gen", initialValue = 100, allocationSize = 1)
@GeneratedValue(strategy = GenerationType.TABLE, generator = "user_gen")

// Project: starts at 1,000
@TableGenerator(name = "project_gen", initialValue = 1000, allocationSize = 1)

// Issue: starts at 10,000
@TableGenerator(name = "issue_gen", initialValue = 10000, allocationSize = 1)
```

`TABLE` strategy maintains a separate table that tracks the next ID value. `allocationSize = 1` means IDs increment by 1 each time. This gives visually distinct ID ranges — looking at an ID, you can immediately tell if it's a user (1xx), project (1xxx), or issue (1xxxx).

---

### Security & Authorization

**42. How does your role-based access control work? What are the roles?**

Two roles:
- **roleId = 0**: Project Owner — can create projects, create issues, update issues, delete projects.
- **roleId = 1**: Assignee — can only view assigned issues and update issue status.

The role is stored in the User entity. When a protected action is attempted, the service calls user-service via Feign to check the user's role before allowing the operation.

---

**43. How does one service verify a user's role? Walk me through the inter-service authorization flow.**

Example: Creating an issue in issue-service.

1. Client sends `POST /api/issues/create-issue` with `userId` in the body.
2. Issue-service's controller receives the request.
3. Before creating the issue, it calls `userFeign.getUserRoleById(userId)` — a Feign call that goes through the API Gateway to user-service.
4. User-service's `GET /api/users/{userId}/role` returns the `roleId` (0 or 1).
5. Issue-service checks: if `roleId != 0`, throw `AccessDeniedException("Only project owners can create issues")`.
6. If `roleId == 0`, proceed with issue creation.

---

**44. Why BCrypt for password encryption? How does BCrypt hashing work internally?**

**Why BCrypt**:
- It's a **one-way hash** — you can't reverse it to get the password.
- It includes a built-in **salt** — same password gives different hashes every time. Prevents rainbow table attacks.
- It has a **cost factor** — you can make it slower to resist brute-force attacks.

**How it works**:
1. Generate a random salt (16 bytes).
2. Combine salt + password.
3. Run the Blowfish cipher with the cost factor (default 10 = 2^10 = 1024 rounds).
4. Output = `$2a$10$<salt><hash>` — the algorithm, cost, salt, and hash encoded together.

**Verification**: BCrypt extracts the salt from the stored hash, hashes the input password with the same salt, and compares.

In my code: `BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(); encoder.encode(password)` to hash, `encoder.matches(raw, hashed)` to verify.

---

**45. You don't have JWT or Spring Security — how do you maintain user sessions?**

Currently, I don't maintain server-side sessions. The login endpoint verifies credentials and returns the user object. The frontend stores user data (userId, role) in local state/localStorage and sends userId with subsequent requests. Each service validates the userId/role via Feign calls.

**This is a limitation** — there's no token expiry, no session invalidation. It works for a demo/learning project but isn't production-secure.

---

**46. What would you add if you needed to implement JWT-based authentication?**

1. Add **Spring Security** + `jjwt` dependency.
2. On login, generate a JWT containing `{ userId, role, exp }` signed with a secret key.
3. Return the JWT to the client → client stores it and sends in `Authorization: Bearer <token>` header.
4. Add a **JwtAuthFilter** (extends `OncePerRequestFilter`) in each service that:
   - Extracts the token from the header.
   - Validates signature and expiry.
   - Sets the `SecurityContext` with the authenticated user.
5. Use `@PreAuthorize("hasRole('PROJECT_OWNER')")` for method-level security.
6. Alternatively, validate JWT only at the **API Gateway level** and forward validated claims as headers to downstream services.

---

### CORS & Gateway

**47. Why did you need CORS configuration? What problem does it solve?**

**CORS (Cross-Origin Resource Sharing)**: Browsers block requests from one origin (e.g., `localhost:3000`) to a different origin (e.g., `localhost:8086`) for security. Since my React frontend runs on a different port/domain than the API Gateway, the browser blocks the API calls by default.

CORS configuration tells the browser: "It's okay to accept requests from this origin." Without it, every frontend API call would fail with a CORS error.

---

**48. Where did you configure CORS — at the Gateway level or individual services?**

At the **API Gateway level** only. Since all client requests enter through the Gateway (port 8086), configuring CORS there covers all services. I configured:
- `allowedOrigins: *` (all origins — for development; in production, restrict to frontend domain)
- `allowedMethods: GET, POST, PUT, DELETE, PATCH`
- `allowedHeaders: *`
- `maxAge: 3600` (preflight cache for 1 hour)

Individual services don't need CORS config since they only receive requests from the Gateway (same-origin from the browser's perspective).

---

### Docker & CI/CD

**49. How did you containerize your services? Walk me through your Dockerfile.**

```dockerfile
FROM eclipse-temurin:17-jre-alpine    # Base image: Java 17 JRE (lightweight Alpine)
COPY target/user-service-v1.0.0.jar user-service-v1.0.0.jar  # Copy built JAR
EXPOSE 8081                           # Document the port
ENTRYPOINT ["java","-jar","user-service-v1.0.0.jar"]  # Run the JAR
```

I used `eclipse-temurin:17-jre-alpine` — it's a minimal JRE image (~170MB vs ~500MB for full JDK), reducing container size. I only need the JRE since the JAR is already compiled.

---

**50. How does your AWS CodeBuild pipeline work? What does the buildspec.yml do?**

The `buildspec.yml` defines 3 phases:

1. **pre_build**: 
   - `mvn clean install -DskipTests` — builds the JAR.
   - Logs into **AWS ECR** (Elastic Container Registry) to push Docker images.

2. **build**:
   - `docker build -t $REPOSITORY_URI:latest .` — builds the Docker image.
   - Tags it with the build ID for versioning.

3. **post_build**:
   - Pushes both `latest` and build-specific tagged images to ECR.
   - Generates `imagedefinitions.json` — used by ECS to know which image to deploy.

The pipeline triggers on code push → builds JAR → builds Docker image → pushes to ECR.

---

**51. How did you deploy multiple microservices to EC2? Did you use Docker Compose?**

Each service runs as a separate Docker container on EC2. I pulled images from ECR and ran them individually with `docker run` specifying the port mappings. Each service exposes its own port (8081, 8082, 8083, 8086, 8761).

For a more production-ready setup, I'd use **Docker Compose** to define all services in one `docker-compose.yml` and bring them up with a single command, or use **ECS** for managed orchestration.

---

**52. How do services find each other after deployment on EC2?**

All services are configured to register with Eureka at a specific EC2 IP:
```properties
eureka.client.service-url.defaultZone=http://ec2-18-207-121-223.compute-1.amazonaws.com:8761/eureka/
eureka.instance.prefer-ip-address=true
```

`prefer-ip-address=true` ensures services register with their IP (not hostname) — important on EC2 where hostnames may not resolve between instances. Once registered, the Gateway and Feign clients resolve services by name through Eureka.

---

### Cascading Operations

**53. What happens when you delete a project? How are related issues handled?**

When `DELETE /api/projects/{projectId}` is called:
1. Project-service verifies the caller is the project owner.
2. Project-service calls `issueFeign.deleteIssuesByProjectId(projectId)` — a Feign call to issue-service via the Gateway.
3. Issue-service deletes all issues where `project_id = projectId`.
4. After issues are cleaned up, project-service deletes the project from its own database.

This ensures no orphan issues remain after a project is deleted.

---

**54. How did you implement cascade delete across services without foreign keys?**

Since each service has its own database, there are no cross-database foreign keys. Instead:
- I use **application-level cascading** via Feign calls.
- Project-service explicitly calls issue-service's delete endpoint before deleting itself.
- This is a **choreography pattern** — the parent service coordinates the cleanup.

**Risk**: If the Feign call to issue-service fails, the project might get deleted but issues remain (orphans). To handle this properly, I'd implement a **Saga pattern** with compensation (re-create the project if issue deletion fails) or use a message queue for reliable event delivery.

---

### General

**55. What was the hardest bug you faced in this project?**

**Feign routing through Gateway**: Initially, my Feign clients were configured as `@FeignClient(name = "issue-service")` — calling issue-service directly. This worked locally but broke on EC2 because services ran on different machines. The fix was routing all Feign calls through the API Gateway: `@FeignClient(name = "api-gateway", path = "/api/issues")`. The Gateway already had correct routing and load balancing configured.

---

**56. How did you test your microservices? Unit tests? Integration tests?**

- **Unit tests**: Used JUnit 5 + Spring Boot Test for testing service layer logic in isolation.
- **API testing**: Extensively used **Postman** to test all endpoints, including inter-service flows.
- **Manual integration testing**: Started all services locally, tested end-to-end flows (create user → create project → create issue → update status → delete project with cascade).

For production, I'd add Mockito for mocking Feign clients in unit tests and Testcontainers for integration tests with real MySQL.

---

**57. How would you add a new service (e.g., notification-service) to this system?**

1. Create a new Spring Boot project with Eureka Client dependency.
2. Configure `application.properties` — set port (e.g., 8084), Eureka URL, database.
3. Build the service with its own controllers, services, and repository.
4. **Register with Eureka** — add `@EnableDiscoveryClient` and Eureka config. It auto-registers on startup.
5. **Add Gateway route**: Add `spring.cloud.gateway.server.webmvc.routes[3].uri = lb://notification-service` + path predicate in Gateway's `application.properties`.
6. **Add Feign clients** in other services if they need to call notification-service.
7. Containerize with Docker, deploy to EC2, done.

**That's it — no changes needed to existing services** (unless they need to call the new one). This is the power of microservices + service discovery.

---

**58. What are the drawbacks of your current architecture? What would you improve?**

| Drawback | Improvement |
|----------|-------------|
| No JWT/Spring Security | Add JWT auth at Gateway, validate tokens centrally |
| Synchronous Feign calls | Add async messaging (RabbitMQ/Kafka) for non-blocking operations |
| Single Eureka instance | Run Eureka in peer mode (2+ instances) for HA |
| No circuit breaker | Add Resilience4j — if issue-service is down, user-service degrades gracefully |
| `ddl-auto=update` | Use Flyway/Liquibase for schema migrations |
| No centralized logging | Add ELK stack (Elasticsearch, Logstash, Kibana) or AWS CloudWatch |
| No API rate limiting | Add rate limiting at Gateway level |
| No distributed tracing | Add Spring Cloud Sleuth + Zipkin to trace requests across services |
