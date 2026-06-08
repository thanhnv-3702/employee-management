# Phân tích Yêu cầu — Employee Management System

## 1. Tổng quan dự án

| Thuộc tính | Giá trị |
|---|---|
| **Tên dự án** | Employee Management System |
| **Mục tiêu** | Xây dựng hệ thống quản lý nhân viên, học và áp dụng toàn bộ kiến thức Spring Boot |
| **Loại ứng dụng** | Hybrid — REST API + Server-side Web (Thymeleaf) |
| **Đối tượng sử dụng** | Admin (toàn quyền), User (chỉ xem) |

---

## 2. Yêu cầu chức năng (Functional Requirements)

### 2.1. Quản lý Nhân viên (Employee CRUD)

| ID | Yêu cầu | Mô tả | Ưu tiên |
|---|---|---|---|
| FR-01 | Tạo nhân viên | Thêm nhân viên mới qua REST API và form web | Cao |
| FR-02 | Xem danh sách | Hiển thị toàn bộ nhân viên tại `/employees/list` | Cao |
| FR-03 | Xem chi tiết | Lấy thông tin một nhân viên theo ID | Cao |
| FR-04 | Cập nhật | Sửa thông tin nhân viên (chỉ Admin) | Cao |
| FR-05 | Xóa | Xóa nhân viên (chỉ Admin) | Cao |
| FR-06 | Tìm kiếm | Tìm theo tên hoặc phòng ban, hiển thị kết quả | Cao |
| FR-07 | Sinh mã tự động | Tự động sinh employee ID qua `UtilityService` | Trung bình |

### 2.2. Quản lý Phòng ban (Department)

| ID | Yêu cầu | Mô tả | Ưu tiên |
|---|---|---|---|
| FR-08 | Liên kết phòng ban | Mỗi nhân viên thuộc một phòng ban | Cao |
| FR-09 | Thống kê theo phòng ban | Đếm số nhân viên theo từng phòng ban | Cao |

### 2.3. Xác thực & Phân quyền (Authentication & Authorization)

| ID | Yêu cầu | Mô tả | Ưu tiên |
|---|---|---|---|
| FR-10 | Đăng ký | Tạo tài khoản mới (username, password, role) | Cao |
| FR-11 | Đăng nhập | Xác thực và trả JWT token | Cao |
| FR-12 | Phân quyền USER | Chỉ được xem danh sách nhân viên | Cao |
| FR-13 | Phân quyền ADMIN | Toàn quyền CRUD nhân viên | Cao |

### 2.4. Thống kê & Báo cáo (Reporting)

| ID | Yêu cầu | Mô tả | Ưu tiên |
|---|---|---|---|
| FR-14 | Tổng số nhân viên | API trả về tổng số nhân viên (có cache 1 phút) | Cao |
| FR-15 | Thống kê theo phòng ban | Số lượng nhân viên group by department | Cao |
| FR-16 | Trang thống kê | Hiển thị tại `/employees/statistics` (Thymeleaf) | Cao |

### 2.5. Hệ thống & Vận hành

| ID | Yêu cầu | Mô tả | Ưu tiên |
|---|---|---|---|
| FR-17 | Health check | Spring Boot Actuator endpoints | Trung bình |
| FR-18 | Scheduled task | Log "System running" mỗi 30 giây | Trung bình |
| FR-19 | Logging sự kiện | Log khi thêm/sửa/xóa nhân viên | Trung bình |
| FR-20 | Multi-profile | Cấu hình riêng cho dev và prod | Trung bình |

---

## 3. Yêu cầu phi chức năng (Non-Functional Requirements)

| ID | Yêu cầu | Tiêu chí |
|---|---|---|
| NFR-01 | **Validation** | Email hợp lệ, tên không rỗng; dùng Bean Validation (`@NotNull`, `@Size`, `@Email`) |
| NFR-02 | **Error Handling** | Global exception handler (`@ControllerAdvice`); trả 404 khi không tìm thấy |
| NFR-03 | **Caching** | Cache kết quả đếm nhân viên trong 1 phút (`@Cacheable`) |
| NFR-04 | **Security** | Mã hóa password (`PasswordEncoder`); JWT cho REST API |
| NFR-05 | **Logging** | SLF4J + Logback; log level khác nhau theo profile |
| NFR-06 | **Maintainability** | Phân tầng rõ ràng: Controller → Service → Repository |
| NFR-07 | **Testability** | Dependency Injection qua constructor; interface cho service layer |

---

## 4. Công nghệ sử dụng (Technology Stack)

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                    │
│  ┌─────────────────────┐  ┌──────────────────────────┐  │
│  │  REST Controllers   │  │  MVC Controllers         │  │
│  │  (JSON Response)    │  │  (Thymeleaf Templates)   │  │
│  └─────────────────────┘  └──────────────────────────┘  │
├─────────────────────────────────────────────────────────┤
│                    Security Layer                        │
│  Spring Security + JWT + Role-based Access Control      │
├─────────────────────────────────────────────────────────┤
│                    Business Layer                        │
│  Services + DTOs + ModelMapper + Validation             │
├─────────────────────────────────────────────────────────┤
│                    Data Access Layer                     │
│  Spring Data JPA + JpaRepository + Custom @Query        │
├─────────────────────────────────────────────────────────┤
│                    Infrastructure                        │
│  MySQL/PostgreSQL │ Cache │ Scheduler │ Actuator        │
└─────────────────────────────────────────────────────────┘
```

| Thành phần | Công nghệ | Ghi chú |
|---|---|---|
| Framework | Spring Boot 3.x | Java 17+ |
| ORM | Spring Data JPA | Hibernate |
| Database | MySQL hoặc PostgreSQL | Cấu hình theo profile |
| Web Template | Thymeleaf | Server-side rendering |
| Security | Spring Security + JWT | jjwt library |
| Validation | Jakarta Bean Validation | Hibernate Validator |
| Mapping | ModelMapper | Entity ↔ DTO |
| Caching | Spring Cache (Caffeine) | TTL 1 phút |
| Logging | SLF4J + Logback | Profile-based config |
| Monitoring | Spring Boot Actuator | Health, metrics |
| Build | Maven / Gradle | Spring Initializr |

---

## 5. Actors & Use Cases

### 5.1. Actors

| Actor | Mô tả |
|---|---|
| **Guest** | Chưa đăng nhập — chỉ truy cập trang login/register |
| **User** | Đã đăng nhập — xem danh sách, tìm kiếm, xem thống kê |
| **Admin** | Đã đăng nhập — toàn quyền CRUD + thống kê |

### 5.2. Use Case Diagram

```mermaid
graph TB
    Guest((Guest))
    User((User))
    Admin((Admin))

    subgraph Authentication
        UC1[Đăng ký]
        UC2[Đăng nhập]
    end

    subgraph Employee Management
        UC3[Xem danh sách nhân viên]
        UC4[Tìm kiếm nhân viên]
        UC5[Thêm nhân viên]
        UC6[Sửa nhân viên]
        UC7[Xóa nhân viên]
    end

    subgraph Reporting
        UC8[Xem tổng số nhân viên]
        UC9[Xem thống kê theo phòng ban]
    end

    Guest --> UC1
    Guest --> UC2
    User --> UC3
    User --> UC4
    User --> UC8
    User --> UC9
    Admin --> UC3
    Admin --> UC4
    Admin --> UC5
    Admin --> UC6
    Admin --> UC7
    Admin --> UC8
    Admin --> UC9
```

---

## 6. Phân rã theo Module học tập

| Module | Chủ đề | Deliverables trong dự án |
|---|---|---|
| 1 | Spring Boot cơ bản | Project init, `/hello` endpoint |
| 2 | IoC & DI | `UtilityService`, custom beans |
| 3 | REST API | Employee REST endpoints |
| 4 | Spring Data JPA | Entity, Repository, CRUD + Search |
| 5 | Validation & Exception | `@Valid`, `@ControllerAdvice` |
| 6 | MVC + Thymeleaf | Web pages: list, add, search |
| 7 | Logging & Profiles | `application-dev.yml`, `application-prod.yml` |
| 8 | Actuator & Scheduling | Health check, scheduled log |
| 9 | Spring Security | JWT auth, RBAC |
| 10 | Reporting | Statistics API + Thymeleaf page |

---

## 7. Ràng buộc & Giả định

### Ràng buộc
- Database phải là MySQL hoặc PostgreSQL (relational)
- Phải sử dụng Spring Boot ecosystem (không dùng framework khác)
- Phải có cả REST API và giao diện web Thymeleaf

### Giả định
- Một nhân viên thuộc đúng một phòng ban (Many-to-One)
- Role mặc định khi đăng ký là `USER` (Admin tạo thủ công hoặc seed data)
- JWT token có thời hạn cố định (ví dụ: 24 giờ)
- Cache sử dụng in-memory (Caffeine), không cần Redis
- Không yêu cầu phân trang (pagination) trong scope hiện tại
- Không yêu cầu upload file/avatar

---

## 8. Ma trận truy vết (Traceability Matrix)

| Yêu cầu | Module | Component | Endpoint / Page |
|---|---|---|---|
| FR-01 | 3, 4, 6 | `EmployeeController`, `EmployeeService` | `POST /api/employees`, `/employees/add` |
| FR-02 | 3, 4, 6 | `EmployeeController`, `EmployeeService` | `GET /api/employees`, `/employees/list` |
| FR-03 | 3, 4 | `EmployeeController` | `GET /api/employees/{id}` |
| FR-04 | 3, 4 | `EmployeeController` | `PUT /api/employees/{id}` |
| FR-05 | 3, 4 | `EmployeeController` | `DELETE /api/employees/{id}` |
| FR-06 | 4, 6 | `EmployeeRepository`, `EmployeeController` | `GET /api/employees/search`, `/employees/search` |
| FR-10 | 9 | `AuthController`, `AuthService` | `POST /api/auth/register` |
| FR-11 | 9 | `AuthController`, `JwtService` | `POST /api/auth/login` |
| FR-14 | 8, 10 | `ReportService` (cached) | `GET /api/reports/total` |
| FR-15 | 10 | `ReportRepository` | `GET /api/reports/by-department` |
| FR-16 | 10 | `ReportController` (MVC) | `/employees/statistics` |
| FR-18 | 8 | `ScheduledTasks` | Background (30s interval) |
| FR-19 | 7 | `EmployeeService` | Service-level logging |
| FR-20 | 7 | `application-*.yml` | Profile configuration |
