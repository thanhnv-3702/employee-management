# Thiết kế Database — Employee Management System

## 1. Tổng quan

- **DBMS:** MySQL 8.x (dev) / PostgreSQL 15.x (prod)
- **ORM:** Hibernate qua Spring Data JPA
- **Naming convention:** snake_case cho table/column, singular table name
- **ID Strategy:** `GenerationType.IDENTITY` (auto-increment)
- **Audit fields:** `created_at`, `updated_at` trên mọi bảng nghiệp vụ

---

## 2. ERD chi tiết

```mermaid
erDiagram
    departments {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR_100 name UK "NOT NULL"
        VARCHAR_255 description "NULLABLE"
        TIMESTAMP created_at "DEFAULT CURRENT_TIMESTAMP"
        TIMESTAMP updated_at "ON UPDATE CURRENT_TIMESTAMP"
    }

    employees {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR_20 employee_code UK "NOT NULL"
        VARCHAR_100 name "NOT NULL"
        VARCHAR_150 email UK "NOT NULL"
        BIGINT department_id FK "NOT NULL"
        TIMESTAMP created_at "DEFAULT CURRENT_TIMESTAMP"
        TIMESTAMP updated_at "ON UPDATE CURRENT_TIMESTAMP"
    }

    users {
        BIGINT id PK "AUTO_INCREMENT"
        VARCHAR_50 username UK "NOT NULL"
        VARCHAR_255 password "NOT NULL, BCrypt"
        VARCHAR_150 email UK "NOT NULL"
        VARCHAR_20 role "NOT NULL, ENUM"
        BOOLEAN enabled "DEFAULT TRUE"
        TIMESTAMP created_at "DEFAULT CURRENT_TIMESTAMP"
    }

    departments ||--o{ employees : "1:N"
```

---

## 3. DDL Scripts

### 3.1. MySQL

```sql
CREATE DATABASE IF NOT EXISTS emp_mgmt_dev
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE emp_mgmt_dev;

-- =====================
-- Table: departments
-- =====================
CREATE TABLE departments (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
                               ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_departments_name (name)
) ENGINE=InnoDB;

-- =====================
-- Table: employees
-- =====================
CREATE TABLE employees (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    employee_code  VARCHAR(20)  NOT NULL,
    name           VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL,
    department_id  BIGINT       NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
                                  ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_employees_code (employee_code),
    UNIQUE KEY uk_employees_email (email),
    KEY idx_employees_department (department_id),
    KEY idx_employees_name (name),
    CONSTRAINT fk_employees_department
        FOREIGN KEY (department_id) REFERENCES departments(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================
-- Table: users
-- =====================
CREATE TABLE users (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    username   VARCHAR(50)  NOT NULL,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(150) NOT NULL,
    role       VARCHAR(20)  NOT NULL DEFAULT 'USER',
    enabled    BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_username (username),
    UNIQUE KEY uk_users_email (email),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'USER'))
) ENGINE=InnoDB;
```

### 3.2. PostgreSQL

```sql
CREATE DATABASE emp_mgmt_prod;

CREATE TABLE departments (
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE employees (
    id             BIGSERIAL PRIMARY KEY,
    employee_code  VARCHAR(20)  NOT NULL UNIQUE,
    name           VARCHAR(100) NOT NULL,
    email          VARCHAR(150) NOT NULL UNIQUE,
    department_id  BIGINT       NOT NULL REFERENCES departments(id),
    created_at     TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_employees_department ON employees(department_id);
CREATE INDEX idx_employees_name ON employees(name);

CREATE TABLE users (
    id         BIGSERIAL PRIMARY KEY,
    username   VARCHAR(50)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    role       VARCHAR(20)  NOT NULL DEFAULT 'USER'
               CHECK (role IN ('ADMIN', 'USER')),
    enabled    BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
```

---

## 4. JPA Entity Mapping

### 4.1. Department Entity

```java
@Entity
@Table(name = "departments")
@Getter @Setter @NoArgsConstructor
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private List<Employee> employees = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

### 4.2. Employee Entity

```java
@Entity
@Table(name = "employees")
@Getter @Setter @NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_code", nullable = false, unique = true, length = 20)
    private String employeeCode;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank
    @Email
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
```

### 4.3. User Entity

```java
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean enabled = true;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // UserDetails methods
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }
}
```

---

## 5. Repository Queries

### 5.1. EmployeeRepository

```java
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    // Search by name (case-insensitive, partial match)
    List<Employee> findByNameContainingIgnoreCase(String name);

    // Search by department
    List<Employee> findByDepartmentId(Long departmentId);

    // Combined search
    List<Employee> findByNameContainingIgnoreCaseAndDepartmentId(
        String name, Long departmentId);

    // Check duplicate email
    boolean existsByEmail(String email);

    // Reporting: count by department
    @Query("SELECT e.department.name, COUNT(e) " +
           "FROM Employee e GROUP BY e.department.id, e.department.name " +
           "ORDER BY COUNT(e) DESC")
    List<Object[]> countEmployeesByDepartment();
}
```

### 5.2. UserRepository

```java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
}
```

---

## 6. Seed Data

```sql
-- Departments
INSERT INTO departments (name, description) VALUES
('Engineering',    'Phòng Kỹ thuật và Phát triển sản phẩm'),
('Human Resources','Phòng Quản lý Nhân sự'),
('Marketing',      'Phòng Marketing và Truyền thông'),
('Finance',        'Phòng Tài chính và Kế toán'),
('Operations',     'Phòng Vận hành');

-- Admin user (password: admin123 — BCrypt hash)
INSERT INTO users (username, password, email, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsSN6MBYdEnL5fPQKO',
 'admin@company.com', 'ADMIN');

-- Sample user (password: user123)
INSERT INTO users (username, password, email, role) VALUES
('user1', '$2a$10$8K1p/a0dL1LXMIgoEDFrwOfMQsU1.X2qVQz8V5fPQKOeIjZRGdjGj',
 'user1@company.com', 'USER');

-- Sample employees
INSERT INTO employees (employee_code, name, email, department_id) VALUES
('EMP-20250608-001', 'Nguyen Van An',    'an.nguyen@company.com',  1),
('EMP-20250608-002', 'Tran Thi Binh',    'binh.tran@company.com',  2),
('EMP-20250608-003', 'Le Van Cuong',     'cuong.le@company.com',   1),
('EMP-20250608-004', 'Pham Thi Dung',    'dung.pham@company.com',  3),
('EMP-20250608-005', 'Hoang Van Em',     'em.hoang@company.com',   4),
('EMP-20250608-006', 'Vo Thi Phuong',    'phuong.vo@company.com',  1),
('EMP-20250608-007', 'Dang Van Giang',   'giang.dang@company.com', 5),
('EMP-20250608-008', 'Bui Thi Hoa',      'hoa.bui@company.com',    2);
```

---

## 7. Index Strategy

| Table | Index | Columns | Lý do |
|---|---|---|---|
| `employees` | `idx_employees_department` | `department_id` | FK join, filter by department |
| `employees` | `idx_employees_name` | `name` | Search by name (LIKE query) |
| `employees` | `uk_employees_email` | `email` | Unique constraint + lookup |
| `employees` | `uk_employees_code` | `employee_code` | Unique business key |
| `departments` | `uk_departments_name` | `name` | Prevent duplicate dept |
| `users` | `uk_users_username` | `username` | Login lookup |

---

## 8. Data Integrity Rules

| Rule | Implementation |
|---|---|
| Employee phải thuộc department tồn tại | FK constraint `ON DELETE RESTRICT` |
| Email nhân viên không trùng | UNIQUE constraint + service-level check |
| Không xóa department còn nhân viên | `ON DELETE RESTRICT` |
| Role chỉ ADMIN hoặc USER | CHECK constraint (PostgreSQL) / enum (Java) |
| Password phải hash trước khi lưu | `PasswordEncoder` trong AuthService |
| Employee code tự động sinh | `UtilityService.generateEmployeeCode()` |
