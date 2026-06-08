# Thiết kế Kiến trúc Hệ thống — Employee Management System

## 1. Kiến trúc tổng thể (High-Level Architecture)

```mermaid
graph TB
    subgraph Client Layer
        Browser[Web Browser]
        APIClient[API Client / Postman]
    end

    subgraph Application["Spring Boot Application (employee-management)"]
        subgraph Presentation
            MVC[MVC Controllers<br/>Thymeleaf Views]
            REST[REST Controllers<br/>JSON API]
        end

        subgraph Security
            Filter[JWT Auth Filter]
            SecConfig[Security Config]
        end

        subgraph Business
            EmpSvc[EmployeeService]
            AuthSvc[AuthService]
            ReportSvc[ReportService]
            UtilSvc[UtilityService]
        end

        subgraph CrossCutting
            ExcHandler[GlobalExceptionHandler]
            CacheMgr[Cache Manager]
            Scheduler[Scheduled Tasks]
            Logger[SLF4J Logger]
        end

        subgraph Data Access
            EmpRepo[EmployeeRepository]
            DeptRepo[DepartmentRepository]
            UserRepo[UserRepository]
            ReportRepo[ReportRepository]
        end
    end

    subgraph Infrastructure
        DB[(MySQL / PostgreSQL)]
        Actuator[Actuator Endpoints]
    end

    Browser --> MVC
    APIClient --> REST
    MVC --> Filter
    REST --> Filter
    Filter --> SecConfig
    SecConfig --> EmpSvc
    SecConfig --> AuthSvc
    SecConfig --> ReportSvc
    EmpSvc --> EmpRepo
    EmpSvc --> DeptRepo
    EmpSvc --> UtilSvc
    AuthSvc --> UserRepo
    ReportSvc --> ReportRepo
    ReportSvc --> CacheMgr
    EmpRepo --> DB
    DeptRepo --> DB
    UserRepo --> DB
    ReportRepo --> DB
    Scheduler --> Logger
    Actuator --> Application
```

### Nguyên tắc thiết kế

1. **Layered Architecture** — Tách biệt rõ Presentation, Business, Data Access
2. **Dependency Injection** — Constructor injection, interface-based services
3. **Single Responsibility** — Mỗi class một trách nhiệm
4. **DTO Pattern** — Tách API contract khỏi database entity
5. **Fail-Fast Validation** — Validate ở controller layer trước khi vào service

---

## 2. Cấu trúc Package

```
com.example.employeemanagement/
│
├── EmployeeManagementApplication.java          # Entry point
│
├── config/
│   ├── SecurityConfig.java                     # Spring Security + JWT
│   ├── JwtConfig.java                          # JWT properties
│   ├── CacheConfig.java                        # @EnableCaching, Caffeine
│   ├── ModelMapperConfig.java                  # @Bean ModelMapper
│   ├── PasswordEncoderConfig.java              # @Bean PasswordEncoder
│   └── WebMvcConfig.java                       # View resolver, interceptors
│
├── controller/
│   ├── api/
│   │   ├── EmployeeApiController.java          # REST: CRUD + Search
│   │   ├── AuthApiController.java              # REST: Register + Login
│   │   └── ReportApiController.java            # REST: Statistics
│   └── web/
│       ├── EmployeeWebController.java          # MVC: list, add, search
│       ├── AuthWebController.java              # MVC: login, register pages
│       └── ReportWebController.java            # MVC: /employees/statistics
│
├── dto/
│   ├── request/
│   │   ├── EmployeeCreateRequest.java
│   │   ├── EmployeeUpdateRequest.java
│   │   ├── LoginRequest.java
│   │   └── RegisterRequest.java
│   └── response/
│       ├── EmployeeResponse.java
│       ├── AuthResponse.java
│       ├── DepartmentStatResponse.java
│       └── ApiResponse.java                    # Wrapper chung
│
├── entity/
│   ├── Employee.java
│   ├── Department.java
│   └── User.java
│
├── enums/
│   └── Role.java                               # ADMIN, USER
│
├── exception/
│   ├── ResourceNotFoundException.java
│   ├── DuplicateEmailException.java
│   ├── UnauthorizedException.java
│   └── GlobalExceptionHandler.java             # @ControllerAdvice
│
├── repository/
│   ├── EmployeeRepository.java
│   ├── DepartmentRepository.java
│   └── UserRepository.java
│
├── security/
│   ├── JwtService.java                         # Generate & validate JWT
│   ├── JwtAuthFilter.java                      # OncePerRequestFilter
│   └── CustomUserDetailsService.java           # Load user for Spring Security
│
├── service/
│   ├── EmployeeService.java
│   ├── AuthService.java
│   ├── ReportService.java
│   └── UtilityService.java                     # ID generation, formatting
│
├── scheduler/
│   └── SystemHealthScheduler.java              # @Scheduled every 30s
│
└── util/
    └── Constants.java
```

---

## 3. Thiết kế từng tầng (Layer Design)

### 3.1. Presentation Layer

Hệ thống có **hai kênh presentation** song song:

```mermaid
graph LR
    subgraph REST Channel
        R1[EmployeeApiController]
        R2[AuthApiController]
        R3[ReportApiController]
    end

    subgraph MVC Channel
        M1[EmployeeWebController]
        M2[AuthWebController]
        M3[ReportWebController]
    end

    subgraph Shared Services
        S1[EmployeeService]
        S2[AuthService]
        S3[ReportService]
    end

    R1 --> S1
    R2 --> S2
    R3 --> S3
    M1 --> S1
    M2 --> S2
    M3 --> S3
```

| Kênh | Controller | Response Type | Use Case |
|---|---|---|---|
| REST | `*ApiController` | `ResponseEntity<T>` JSON | API client, mobile, SPA |
| MVC | `*WebController` | Thymeleaf view name | Browser truy cập trực tiếp |

**Quy tắc:**
- REST controllers dùng `@RestController` + `@RequestMapping("/api/...")`
- MVC controllers dùng `@Controller` + return view name
- Cả hai kênh gọi chung service layer — không duplicate business logic

### 3.2. Business Layer (Service)

```mermaid
classDiagram
    class EmployeeService {
        -EmployeeRepository employeeRepository
        -DepartmentRepository departmentRepository
        -UtilityService utilityService
        -ModelMapper modelMapper
        +createEmployee(request) EmployeeResponse
        +getAllEmployees() List~EmployeeResponse~
        +getEmployeeById(id) EmployeeResponse
        +updateEmployee(id, request) EmployeeResponse
        +deleteEmployee(id) void
        +searchEmployees(name, deptId) List~EmployeeResponse~
    }

    class AuthService {
        -UserRepository userRepository
        -PasswordEncoder passwordEncoder
        -JwtService jwtService
        +register(request) AuthResponse
        +login(request) AuthResponse
    }

    class ReportService {
        -EmployeeRepository employeeRepository
        +getTotalEmployeeCount() Long
        +getEmployeeCountByDepartment() List~DepartmentStatResponse~
    }

    class UtilityService {
        +generateEmployeeCode() String
        +formatFullName(first, last) String
    }

    EmployeeService --> UtilityService
```

**Trách nhiệm từng service:**

| Service | Trách nhiệm | Ghi chú |
|---|---|---|
| `EmployeeService` | CRUD + Search + Validation logic | Log mỗi thao tác add/edit/delete |
| `AuthService` | Register, Login, JWT generation | Hash password trước khi lưu |
| `ReportService` | Aggregation queries | `@Cacheable` cho total count |
| `UtilityService` | Helper functions | `@Service` bean, inject vào EmployeeService |

### 3.3. Data Access Layer (Repository)

```mermaid
classDiagram
    class EmployeeRepository {
        <<interface>>
        +findByNameContainingIgnoreCase(name) List~Employee~
        +findByDepartmentId(deptId) List~Employee~
        +findByNameContainingAndDepartmentId(name, deptId) List~Employee~
        +countByDepartmentId(deptId) Long
    }

    class DepartmentRepository {
        <<interface>>
        +findByName(name) Optional~Department~
    }

    class UserRepository {
        <<interface>>
        +findByUsername(username) Optional~User~
        +existsByUsername(username) boolean
        +existsByEmail(email) boolean
    }

    EmployeeRepository --|> JpaRepository
    DepartmentRepository --|> JpaRepository
    UserRepository --|> JpaRepository
```

**Custom queries cho reporting (Module 10):**

```java
// Trong EmployeeRepository hoặc ReportRepository
@Query("SELECT d.name, COUNT(e) FROM Employee e " +
       "JOIN e.department d GROUP BY d.id, d.name")
List<Object[]> countEmployeesByDepartment();

@Query("SELECT COUNT(e) FROM Employee e")
Long countTotalEmployees();
```

---

## 4. Thiết kế Database

### 4.1. ERD (Entity Relationship Diagram)

```mermaid
erDiagram
    DEPARTMENT {
        bigint id PK
        varchar name UK "NOT NULL, max 100"
        varchar description "max 255"
        timestamp created_at
        timestamp updated_at
    }

    EMPLOYEE {
        bigint id PK
        varchar employee_code UK "auto-generated"
        varchar name "NOT NULL, max 100"
        varchar email UK "NOT NULL, valid email"
        bigint department_id FK
        timestamp created_at
        timestamp updated_at
    }

    USER {
        bigint id PK
        varchar username UK "NOT NULL, max 50"
        varchar password "NOT NULL, BCrypt hashed"
        varchar email UK "NOT NULL"
        enum role "ADMIN | USER"
        boolean enabled "default true"
        timestamp created_at
    }

    DEPARTMENT ||--o{ EMPLOYEE : "has many"
```

### 4.2. Chi tiết bảng

#### `departments`

| Column | Type | Constraint | Mô tả |
|---|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `name` | VARCHAR(100) | NOT NULL, UNIQUE | Tên phòng ban |
| `description` | VARCHAR(255) | NULLABLE | Mô tả |
| `created_at` | TIMESTAMP | NOT NULL | Tự động set |
| `updated_at` | TIMESTAMP | NOT NULL | Tự động update |

#### `employees`

| Column | Type | Constraint | Mô tả |
|---|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `employee_code` | VARCHAR(20) | NOT NULL, UNIQUE | Sinh tự động: `EMP-YYYYMMDD-XXX` |
| `name` | VARCHAR(100) | NOT NULL | Họ tên nhân viên |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE | Email công ty |
| `department_id` | BIGINT | FK → departments.id | Phòng ban |
| `created_at` | TIMESTAMP | NOT NULL | |
| `updated_at` | TIMESTAMP | NOT NULL | |

#### `users`

| Column | Type | Constraint | Mô tả |
|---|---|---|---|
| `id` | BIGINT | PK, AUTO_INCREMENT | |
| `username` | VARCHAR(50) | NOT NULL, UNIQUE | Tên đăng nhập |
| `password` | VARCHAR(255) | NOT NULL | BCrypt hash |
| `email` | VARCHAR(150) | NOT NULL, UNIQUE | |
| `role` | VARCHAR(20) | NOT NULL | `ADMIN` hoặc `USER` |
| `enabled` | BOOLEAN | DEFAULT TRUE | Tài khoản active |
| `created_at` | TIMESTAMP | NOT NULL | |

### 4.3. Seed Data

```sql
-- Departments
INSERT INTO departments (name, description) VALUES
('Engineering', 'Phòng Kỹ thuật'),
('Human Resources', 'Phòng Nhân sự'),
('Marketing', 'Phòng Marketing'),
('Finance', 'Phòng Tài chính');

-- Admin user (password: admin123)
INSERT INTO users (username, password, email, role) VALUES
('admin', '$2a$10$...', 'admin@company.com', 'ADMIN');

-- Sample employees
INSERT INTO employees (employee_code, name, email, department_id) VALUES
('EMP-20250608-001', 'Nguyen Van A', 'a.nguyen@company.com', 1),
('EMP-20250608-002', 'Tran Thi B', 'b.tran@company.com', 2);
```

---

## 5. Thiết kế Security

### 5.1. Authentication Flow (JWT)

```mermaid
sequenceDiagram
    participant C as Client
    participant F as JwtAuthFilter
    participant A as AuthController
    participant S as AuthService
    participant DB as Database

    Note over C,DB: Đăng ký
    C->>A: POST /api/auth/register {username, password, email}
    A->>S: register(request)
    S->>S: BCrypt hash password
    S->>DB: Save User (role=USER)
    S-->>A: AuthResponse (token)
    A-->>C: 201 Created + JWT

    Note over C,DB: Đăng nhập
    C->>A: POST /api/auth/login {username, password}
    A->>S: login(request)
    S->>DB: Find user by username
    S->>S: Verify password
    S->>S: Generate JWT (sub, role, exp)
    S-->>A: AuthResponse (token)
    A-->>C: 200 OK + JWT

    Note over C,DB: Truy cập API có bảo vệ
    C->>F: GET /api/employees (Authorization: Bearer {token})
    F->>F: Validate JWT signature & expiry
    F->>F: Extract role from claims
    F->>A: Forward request (authenticated)
    A-->>C: 200 OK + data
```

### 5.2. Authorization Matrix

| Endpoint / Page | Guest | USER | ADMIN |
|---|---|---|---|
| `POST /api/auth/register` | ✅ | ✅ | ✅ |
| `POST /api/auth/login` | ✅ | ✅ | ✅ |
| `GET /api/employees` | ❌ | ✅ | ✅ |
| `GET /api/employees/{id}` | ❌ | ✅ | ✅ |
| `GET /api/employees/search` | ❌ | ✅ | ✅ |
| `POST /api/employees` | ❌ | ❌ | ✅ |
| `PUT /api/employees/{id}` | ❌ | ❌ | ✅ |
| `DELETE /api/employees/{id}` | ❌ | ❌ | ✅ |
| `GET /api/reports/**` | ❌ | ✅ | ✅ |
| `/employees/list` | ❌ | ✅ | ✅ |
| `/employees/add` | ❌ | ❌ | ✅ |
| `/employees/statistics` | ❌ | ✅ | ✅ |
| `/actuator/health` | ✅ | ✅ | ✅ |

### 5.3. Security Configuration

```java
// Phác thảo SecurityConfig
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    // Public endpoints: /api/auth/**, /actuator/health, /css/**, /js/**
    // ADMIN only: POST/PUT/DELETE /api/employees/**, /employees/add
    // Authenticated: tất cả còn lại

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/**"))  // REST API stateless
            .sessionManagement(session ->
                session.sessionCreationPolicy(STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/employees/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/employees/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/employees/**").hasRole("ADMIN")
                .requestMatchers("/employees/add").hasRole("ADMIN")
                .anyRequest().authenticated())
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

---

## 6. Thiết kế API

### 6.1. REST API Endpoints

#### Authentication

| Method | Endpoint | Request Body | Response | Auth |
|---|---|---|---|---|
| POST | `/api/auth/register` | `RegisterRequest` | `AuthResponse` | Public |
| POST | `/api/auth/login` | `LoginRequest` | `AuthResponse` | Public |

#### Employee

| Method | Endpoint | Params / Body | Response | Auth |
|---|---|---|---|---|
| GET | `/api/employees` | — | `List<EmployeeResponse>` | USER+ |
| GET | `/api/employees/{id}` | Path: `id` | `EmployeeResponse` | USER+ |
| POST | `/api/employees` | `EmployeeCreateRequest` | `EmployeeResponse` | ADMIN |
| PUT | `/api/employees/{id}` | `EmployeeUpdateRequest` | `EmployeeResponse` | ADMIN |
| DELETE | `/api/employees/{id}` | Path: `id` | `204 No Content` | ADMIN |
| GET | `/api/employees/search` | Query: `name`, `departmentId` | `List<EmployeeResponse>` | USER+ |

#### Reports

| Method | Endpoint | Response | Auth | Cache |
|---|---|---|---|---|
| GET | `/api/reports/total` | `{ "total": 42 }` | USER+ | 1 phút |
| GET | `/api/reports/by-department` | `List<DepartmentStatResponse>` | USER+ | — |

#### System

| Method | Endpoint | Response | Auth |
|---|---|---|---|
| GET | `/hello` | `"Hello, Spring Boot!"` | Public |
| GET | `/actuator/health` | Health status | Public |
| GET | `/actuator/info` | App info | ADMIN |

### 6.2. Response Format chuẩn

```json
{
  "success": true,
  "message": "Employee created successfully",
  "data": { ... },
  "timestamp": "2025-06-08T12:00:00"
}
```

**Error response:**

```json
{
  "success": false,
  "message": "Employee not found with id: 99",
  "errorCode": "EMPLOYEE_NOT_FOUND",
  "timestamp": "2025-06-08T12:00:00",
  "status": 404
}
```

### 6.3. DTO Definitions

```java
// EmployeeCreateRequest
{
  "name": "Nguyen Van A",       // @NotBlank @Size(max=100)
  "email": "a@company.com",     // @NotBlank @Email
  "departmentId": 1             // @NotNull
}

// AuthResponse
{
  "token": "eyJhbGciOiJIUzI1NiIs...",
  "tokenType": "Bearer",
  "username": "admin",
  "role": "ADMIN",
  "expiresIn": 86400
}

// DepartmentStatResponse
{
  "departmentName": "Engineering",
  "employeeCount": 15
}
```

---

## 7. Thiết kế Web Pages (Thymeleaf)

### 7.1. Sơ đồ Navigation

```mermaid
graph TD
    Login["/login"] --> List["/employees/list"]
    Register["/register"] --> Login
    List --> Search["/employees/search"]
    List --> Add["/employees/add<br/>(Admin only)"]
    List --> Stats["/employees/statistics"]
    Add --> List
    Search --> List
```

### 7.2. Template Structure

```
src/main/resources/templates/
├── layout/
│   └── main.html              # Base layout (header, nav, footer)
├── auth/
│   ├── login.html
│   └── register.html
├── employees/
│   ├── list.html              # Bảng danh sách + nút search, add
│   ├── add.html               # Form thêm nhân viên
│   ├── edit.html              # Form sửa nhân viên
│   └── search.html            # Form + kết quả tìm kiếm
├── reports/
│   └── statistics.html        # Biểu đồ/bảng thống kê
└── error/
    ├── 404.html
    └── 500.html
```

### 7.3. Page Specifications

| Page | URL | Method | Model Attributes | Role |
|---|---|---|---|---|
| Login | `/login` | GET | — | Public |
| Register | `/register` | GET/POST | `registerRequest`, `error` | Public |
| Employee List | `/employees/list` | GET | `employees`, `departments` | USER+ |
| Add Employee | `/employees/add` | GET/POST | `employeeRequest`, `departments` | ADMIN |
| Edit Employee | `/employees/edit/{id}` | GET/POST | `employee`, `departments` | ADMIN |
| Search | `/employees/search` | GET | `employees`, `searchQuery` | USER+ |
| Statistics | `/employees/statistics` | GET | `totalCount`, `departmentStats` | USER+ |

---

## 8. Cross-Cutting Concerns

### 8.1. Exception Handling

```mermaid
graph TD
    Req[Request] --> Controller
    Controller -->|throws| Ex1[ResourceNotFoundException]
    Controller -->|throws| Ex2[DuplicateEmailException]
    Controller -->|throws| Ex3[MethodArgumentNotValidException]
    Controller -->|throws| Ex4[AccessDeniedException]

    Ex1 --> Handler[GlobalExceptionHandler]
    Ex2 --> Handler
    Ex3 --> Handler
    Ex4 --> Handler

    Handler --> R404[404 Not Found]
    Handler --> R409[409 Conflict]
    Handler --> R400[400 Bad Request]
    Handler --> R403[403 Forbidden]
```

| Exception | HTTP Status | Error Code |
|---|---|---|
| `ResourceNotFoundException` | 404 | `RESOURCE_NOT_FOUND` |
| `DuplicateEmailException` | 409 | `DUPLICATE_EMAIL` |
| `MethodArgumentNotValidException` | 400 | `VALIDATION_ERROR` |
| `AccessDeniedException` | 403 | `ACCESS_DENIED` |
| `BadCredentialsException` | 401 | `INVALID_CREDENTIALS` |
| `Exception` (generic) | 500 | `INTERNAL_ERROR` |

### 8.2. Caching Strategy

```mermaid
graph LR
    Request["GET /api/reports/total"] --> Check{Cache hit?}
    Check -->|Yes| ReturnCached[Return cached value]
    Check -->|No| QueryDB[Query database]
    QueryDB --> StoreCache[Store in cache<br/>TTL = 60s]
    StoreCache --> ReturnFresh[Return fresh value]
```

| Cache Name | Key | TTL | Evict Trigger |
|---|---|---|---|
| `employeeCount` | `"total"` | 60 giây | Employee add/delete (optional `@CacheEvict`) |

```java
@Cacheable(value = "employeeCount", key = "'total'")
public Long getTotalEmployeeCount() { ... }

@CacheEvict(value = "employeeCount", key = "'total'")
public void createEmployee(...) { ... }
```

### 8.3. Logging Strategy

| Event | Level | Logger | Message Pattern |
|---|---|---|---|
| Employee created | INFO | `EmployeeService` | `Employee created: id={}, name={}` |
| Employee updated | INFO | `EmployeeService` | `Employee updated: id={}, name={}` |
| Employee deleted | INFO | `EmployeeService` | `Employee deleted: id={}` |
| Login success | INFO | `AuthService` | `User logged in: username={}` |
| Login failed | WARN | `AuthService` | `Login failed: username={}` |
| System heartbeat | INFO | `SystemHealthScheduler` | `System running` |
| Unhandled exception | ERROR | `GlobalExceptionHandler` | `Unhandled exception: {}` |

### 8.4. Scheduled Tasks

```java
@Component
public class SystemHealthScheduler {
    @Scheduled(fixedRate = 30_000) // 30 giây
    public void logSystemStatus() {
        log.info("System running");
    }
}
```

---

## 9. Configuration & Profiles

### 9.1. File cấu hình

```
src/main/resources/
├── application.yml              # Common config
├── application-dev.yml          # Development profile
└── application-prod.yml         # Production profile
```

### 9.2. Profile Comparison

| Property | dev | prod |
|---|---|---|
| `spring.datasource.url` | `localhost:3306/emp_mgmt_dev` | `${DB_URL}` (env var) |
| `spring.jpa.hibernate.ddl-auto` | `update` | `validate` |
| `spring.jpa.show-sql` | `true` | `false` |
| `logging.level.com.example` | `DEBUG` | `INFO` |
| `logging.level.org.springframework.security` | `DEBUG` | `WARN` |
| `server.port` | `8080` | `8080` |
| `jwt.secret` | hardcoded dev key | `${JWT_SECRET}` env var |
| `jwt.expiration` | `86400000` (24h) | `86400000` |

### 9.3. application.yml (common)

```yaml
spring:
  application:
    name: employee-management
  profiles:
    active: dev
  thymeleaf:
    cache: false
  cache:
    type: caffeine
    caffeine:
      spec: maximumSize=100,expireAfterWrite=60s

management:
  endpoints:
    web:
      exposure:
        include: health, info, metrics
  endpoint:
    health:
      show-details: when-authorized

jwt:
  expiration: 86400000
```

---

## 10. Sequence Diagrams — Luồng nghiệp vụ chính

### 10.1. Thêm nhân viên (Admin)

```mermaid
sequenceDiagram
    participant A as Admin Browser
    participant WC as EmployeeWebController
    participant ES as EmployeeService
    participant US as UtilityService
    participant ER as EmployeeRepository
    participant DB as Database

    A->>WC: GET /employees/add
    WC-->>A: Render add.html (with departments)

    A->>WC: POST /employees/add (form data)
    WC->>WC: @Valid validation
    WC->>ES: createEmployee(request)
    ES->>US: generateEmployeeCode()
    US-->>ES: "EMP-20250608-003"
    ES->>ER: save(employee)
    ER->>DB: INSERT
    ES->>ES: log.info("Employee created...")
    ES-->>WC: EmployeeResponse
    WC-->>A: Redirect to /employees/list
```

### 10.2. Tìm kiếm nhân viên

```mermaid
sequenceDiagram
    participant U as User
    participant API as EmployeeApiController
    participant ES as EmployeeService
    participant ER as EmployeeRepository

    U->>API: GET /api/employees/search?name=Nguyen&departmentId=1
    API->>ES: searchEmployees("Nguyen", 1)
    ES->>ER: findByNameContainingAndDepartmentId("Nguyen", 1)
    ER-->>ES: List<Employee>
    ES->>ES: Map to EmployeeResponse DTOs
    ES-->>API: List<EmployeeResponse>
    API-->>U: 200 OK + JSON
```

### 10.3. Xem thống kê (cached)

```mermaid
sequenceDiagram
    participant U as User
    participant RC as ReportApiController
    participant RS as ReportService
    participant Cache as Caffeine Cache
    participant ER as EmployeeRepository

    U->>RC: GET /api/reports/total
    RC->>RS: getTotalEmployeeCount()
    RS->>Cache: Check cache "total"
    alt Cache hit
        Cache-->>RS: 42
    else Cache miss
        RS->>ER: count()
        ER-->>RS: 42
        RS->>Cache: Store (TTL 60s)
    end
    RS-->>RC: 42
    RC-->>U: {"total": 42}
```

---

## 11. Deployment Architecture

```mermaid
graph TB
    subgraph Development
        DevApp[Spring Boot App<br/>profile: dev<br/>port: 8080]
        DevDB[(MySQL Dev<br/>localhost:3306)]
        DevApp --> DevDB
    end

    subgraph Production
        LB[Load Balancer / Reverse Proxy<br/>Nginx]
        ProdApp[Spring Boot App<br/>profile: prod<br/>port: 8080]
        ProdDB[(PostgreSQL Prod<br/>Managed DB)]
        LB --> ProdApp
        ProdApp --> ProdDB
    end

    subgraph Monitoring
        Actuator[Actuator<br/>/actuator/health]
        Logs[Log Files<br/>/var/log/employee-mgmt/]
    end

    ProdApp --> Actuator
    ProdApp --> Logs
```

### Build & Run

```bash
# Development
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# Production
./mvnw clean package -DskipTests
java -jar -Dspring.profiles.active=prod target/employee-management-1.0.0.jar
```

---

## 12. Dependencies (pom.xml)

```xml
<dependencies>
    <!-- Core -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-thymeleaf</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- Security -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-security</artifactId>
    </dependency>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt-api</artifactId>
        <version>0.12.5</version>
    </dependency>

    <!-- Cache -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-cache</artifactId>
    </dependency>
    <dependency>
        <groupId>com.github.ben-manes.caffeine</groupId>
        <artifactId>caffeine</artifactId>
    </dependency>

    <!-- Monitoring -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-actuator</artifactId>
    </dependency>

    <!-- Database -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <scope>runtime</scope>
    </dependency>

    <!-- Utilities -->
    <dependency>
        <groupId>org.modelmapper</groupId>
        <artifactId>modelmapper</artifactId>
        <version>3.2.0</version>
    </dependency>

    <!-- Dev -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-devtools</artifactId>
        <scope>runtime</scope>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## 13. Lộ trình triển khai (Implementation Roadmap)

```mermaid
gantt
    title Implementation Roadmap
    dateFormat  YYYY-MM-DD
    section Foundation
    Project Init + Hello API     :m1, 2025-06-09, 1d
    IoC/DI + UtilityService        :m2, after m1, 1d
    section Core
    REST API (in-memory)         :m3, after m2, 2d
    JPA + Database CRUD          :m4, after m3, 2d
    Validation + Exception       :m5, after m4, 1d
    section Web
    Thymeleaf MVC Pages          :m6, after m5, 2d
    Logging + Profiles           :m7, after m6, 1d
    section Advanced
    Actuator + Scheduling        :m8, after m7, 1d
    Caching                      :m8b, after m8, 1d
    Spring Security + JWT        :m9, after m8b, 2d
    Reporting + Statistics       :m10, after m9, 2d
```

| Phase | Modules | Deliverable | Kiểm tra |
|---|---|---|---|
| **Phase 1: Foundation** | 1, 2 | Project chạy được, `/hello` OK, beans configured | `curl localhost:8080/hello` |
| **Phase 2: Core API** | 3, 4, 5 | CRUD + Search qua REST, validation, error handling | Postman collection pass |
| **Phase 3: Web UI** | 6, 7 | Thymeleaf pages, logging, dev/prod profiles | Browser test all pages |
| **Phase 4: Advanced** | 8, 9, 10 | Security, caching, scheduling, reporting | Full integration test |
