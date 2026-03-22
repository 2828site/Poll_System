# AGENTS.md — Poll System Backend

## Project Overview
Spring Boot 3 REST API backend for anonymous voting system. Uses JWT authentication, H2 database.

---

## Build Commands

```bash
# Backend (working directory: backend/)
mvn clean package        # Build JAR
mvn spring-boot:run       # Run dev server on port 8080
mvn test                  # Run tests
mvn test -Dtest=ClassName # Run single test class
```

**Default admin**: `admin` / `admin123`

**H2 Console**: http://localhost:8080/h2-console (JDBC: `jdbc:h2:file:./db/poll`)

---

## Tech Stack

| Category | Library | Version |
|----------|---------|---------|
| Framework | Spring Boot | 3.2 |
| Java | OpenJDK | 17 |
| Security | Spring Security + JWT | - |
| Database | H2 (file-based) | - |
| ORM | Spring Data JPA | - |
| Validation | Hibernate Validator | - |
| JWT | jjwt | 0.12 |
| Lombok | lombok | - |

---

## Package Structure

```
com.poll
├── PollApplication.java          # Main entry point
├── config/
│   ├── SecurityConfig.java       # Spring Security + CORS config
│   └── CorsConfig.java           # CORS settings
├── controller/
│   ├── AuthController.java       # /api/auth/** - login/logout/me
│   ├── PollController.java       # /api/polls/** - CRUD + vote
│   └── AdminController.java      # /api/admins/** - admin management
├── dto/
│   ├── LoginRequest.java
│   ├── PollRequest.java
│   ├── PollResponse.java
│   ├── VoteRequest.java
│   └── PasswordVerifyRequest.java
├── entity/
│   ├── Poll.java                 # Poll entity (UUID, question, options)
│   ├── Option.java               # Option entity (text, votes fingerprint list)
│   └── Admin.java                # Admin entity (username, password, role)
├── exception/
│   └── GlobalExceptionHandler.java # @RestControllerAdvice for error handling
├── repository/
│   ├── PollRepository.java       # JpaRepository<Poll, String>
│   └── AdminRepository.java      # JpaRepository<Admin, Long>
├── security/
│   ├── JwtUtil.java              # Token generation/validation
│   └── JwtAuthenticationFilter.java # OncePerRequestFilter
└── service/
    ├── PollService.java           # Poll business logic
    └── AuthService.java           # Auth + admin management
```

---

## Code Style Guidelines

### Java 17 + Spring Boot 3 Conventions

#### Annotations
- `@RestController` for REST controllers
- `@Service` for business logic
- `@Repository` for data access
- `@Component` for filters/configs
- `@Configuration` for config classes
- `@Entity` for JPA entities
- `@Data`, `@NoArgsConstructor`, `@AllArgsConstructor` from Lombok

#### Class Structure
```java
@RestController
@RequestMapping("/api/resource")
public class ResourceController {

    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    public ResponseEntity<List<Response>> getAll() {
        return ResponseEntity.ok(resourceService.findAll());
    }

    @PostMapping
    public ResponseEntity<Response> create(@RequestBody Request request) {
        return ResponseEntity.ok(resourceService.create(request));
    }
}
```

#### Response Pattern
- Always return `ResponseEntity<T>`
- Use `Map.of("key", value)` for simple responses
- DTOs for structured responses

```java
// Simple response
return ResponseEntity.ok(Map.of("success", true));

// Object response
return ResponseEntity.ok(new PollResponse(...));
```

#### Error Handling
- `GlobalExceptionHandler` catches `RuntimeException` → 400
- Generic `Exception` → 500
- Service throws `RuntimeException` with message

```java
// Service
public Poll findById(String id) {
    return repository.findById(id)
            .orElseThrow(() -> new RuntimeException("Poll not found"));
}

// Controller - exception bubbles up to GlobalExceptionHandler
@GetMapping("/{id}")
public ResponseEntity<Poll> getPoll(@PathVariable String id) {
    return ResponseEntity.ok(pollService.findById(id));
}
```

---

## API Endpoints

### Public (no auth required)
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/login` | Admin login |
| GET | `/api/polls` | List all polls |
| GET | `/api/polls/{id}` | Get poll details |
| POST | `/api/polls/{id}/vote` | Submit vote |
| GET | `/api/polls/{id}/results` | Get poll results |
| POST | `/api/polls/{id}/verify-password` | Verify poll password |

### Protected (requires JWT Bearer token)
| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/auth/logout` | Logout |
| GET | `/api/auth/me` | Get current admin |
| POST | `/api/polls` | Create poll |
| PUT | `/api/polls/{id}` | Update poll |
| DELETE | `/api/polls/{id}` | Delete poll |
| GET | `/api/admins` | List admins |
| POST | `/api/admins` | Create admin |
| PUT | `/api/admins/{id}/password` | Change password |
| DELETE | `/api/admins/{id}` | Delete admin |

---

## Data Model

### Poll Entity
```java
String id;           // UUID
String question;      // Max 200 chars
List<Option> options; // One-to-Many
String type;         // "single" or "multiple"
String password;      // Optional poll password
Long timeLimitStart;  // Unix timestamp
Long timeLimitEnd;    // Unix timestamp
Boolean hasVoted;     // Voting status
Long createdAt;       // Unix timestamp
Long updatedAt;       // Unix timestamp
String createdBy;     // Admin username
```

### Option Entity
```java
String id;           // UUID
String text;         // Option text
List<String> votes;  // Fingerprint list for deduplication
Poll poll;           // Many-to-One
```

### Admin Entity
```java
Long id;
String username;     // Unique
String password;     // BCrypt encoded
Role role;           // SUPER_ADMIN or REGULAR_ADMIN
```

---

## Security

- **Stateless JWT**: Token in `Authorization: Bearer <token>` header
- **Password encoding**: BCrypt via `PasswordEncoder`
- **Vote deduplication**: Browser fingerprint stored in Option.votes list
- **Public endpoints**: `/api/auth/**`, `/api/polls/**`, `/api/admins/**`, `/h2-console/**`

---

## Configuration (application.yml)

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:h2:file:./db/poll
  jpa:
    hibernate:
      ddl-auto: update  # Auto-create tables

jwt:
  secret: poll_system_jwt_secret_key_2024_very_long_and_secure
  expiration: 86400000  # 24 hours

admin:
  username: admin
  password: admin123    # Default admin credentials
```

---

## Common Tasks

### Add new endpoint
1. Add method in `PollService`
2. Add controller method with `@GetMapping/@PostMapping/etc`
3. If needs auth, add to protected endpoints in `SecurityConfig`

### Create new DTO
```java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NewDto {
    private String field;
}
```

### Add entity field
1. Add field to entity class
2. Lombok `@Data` generates getter/setter
3. JPA handles column mapping automatically

### Run tests
```bash
mvn test -Dtest=PollServiceTest
mvn test -Dtest="*ControllerTest"
```
