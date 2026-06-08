# Employee Management System — Tài liệu Dự án

> Mini Project học Spring Boot — Hệ thống Quản lý Nhân viên

## Mục lục

| # | Tài liệu | Mô tả |
|---|---|---|
| 1 | [Phân tích Yêu cầu](./01-requirements-analysis.md) | Functional/non-functional requirements, use cases, traceability matrix |
| 2 | [Thiết kế Kiến trúc Hệ thống](./02-system-architecture.md) | Layered architecture, package structure, security, API, caching, deployment |
| 3 | [Thiết kế Database](./03-database-design.md) | ERD, DDL scripts, JPA entities, seed data |

## Tài liệu gốc (Requirements)

Các yêu cầu gốc từ khóa học được lưu dưới dạng hình ảnh:

| File | Nội dung |
|---|---|
| `anh1.png` | Tổng quan dự án, Module 1-2 |
| `anh2.png` | Module 3-5: REST API, JPA, Validation |
| `anh3.png` | Module 6-8: Thymeleaf, Logging, Actuator |
| `anh4.png` | Module 8-10: Caching, Security, Reporting |

## Tóm tắt Dự án

```
Project:     Employee Management System
Framework:   Spring Boot 3.x + Java 17
Database:    MySQL (dev) / PostgreSQL (prod)
Frontend:    Thymeleaf (server-side)
API:         REST (JSON)
Security:    Spring Security + JWT + RBAC (ADMIN/USER)
```

## Kiến trúc tổng quan

```
┌──────────────┐     ┌──────────────┐
│  REST API    │     │  Thymeleaf   │
│  (JSON)      │     │  (HTML)      │
└──────┬───────┘     └──────┬───────┘
       │                    │
       └────────┬───────────┘
                │
       ┌────────▼───────────┐
       │  Security (JWT)    │
       └────────┬───────────┘
                │
       ┌────────▼───────────┐
       │  Service Layer     │
       │  EmployeeService   │
       │  AuthService       │
       │  ReportService     │
       └────────┬───────────┘
                │
       ┌────────▼───────────┐
       │  Repository (JPA)  │
       └────────┬───────────┘
                │
       ┌────────▼───────────┐
       │  MySQL / PostgreSQL│
       └────────────────────┘
```

## Chạy ứng dụng (MySQL mặc định)

Profile mặc định: `dev` → **MySQL** (`emp_mgmt_dev`, user/pass: `root`/`root`).

### 1. Khởi động MySQL

**Docker (khuyến nghị):**
```bash
docker compose up -d
```

**Hoặc MySQL local** tại `localhost:3306` với user `root` / password `root`.

### 2. Chạy Spring Boot

```bash
export JAVA_HOME="/Library/Java/JavaVirtualMachines/jdk-17.jdk/Contents/Home"
mvn clean package -DskipTests
java -jar target/employee-management-1.0.0.jar
```

Truy cập: http://localhost:8080 — đăng nhập `admin` / `admin123`

> Profile `dev-h2` (H2 in-memory) chỉ dùng khi chưa có MySQL: `--spring.profiles.active=dev-h2`

## Lộ trình triển khai

1. **Phase 1** — Project init, IoC/DI, Hello API
2. **Phase 2** — REST CRUD, JPA, Validation
3. **Phase 3** — Thymeleaf pages, Logging, Profiles
4. **Phase 4** — Security, Caching, Scheduling, Reporting
