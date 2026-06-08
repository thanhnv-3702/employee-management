package com.example.employeemanagement.config;

import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.entity.User;
import com.example.employeemanagement.enums.Role;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile({"dev", "dev-h2"})
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        return args -> {
            if (departmentRepository.count() > 0) {
                return;
            }

            Department engineering = saveDepartment(departmentRepository, "Engineering", "Phòng Kỹ thuật");
            Department hr = saveDepartment(departmentRepository, "Human Resources", "Phòng Nhân sự");
            Department marketing = saveDepartment(departmentRepository, "Marketing", "Phòng Marketing");
            Department finance = saveDepartment(departmentRepository, "Finance", "Phòng Tài chính");

            saveEmployee(employeeRepository, "EMP-20250608-001", "Nguyen Van An",
                    "an.nguyen@company.com", engineering);
            saveEmployee(employeeRepository, "EMP-20250608-002", "Tran Thi Binh",
                    "binh.tran@company.com", hr);
            saveEmployee(employeeRepository, "EMP-20250608-003", "Le Van Cuong",
                    "cuong.le@company.com", engineering);
            saveEmployee(employeeRepository, "EMP-20250608-004", "Pham Thi Dung",
                    "dung.pham@company.com", marketing);
            saveEmployee(employeeRepository, "EMP-20250608-005", "Hoang Van Em",
                    "em.hoang@company.com", finance);

            saveUser(userRepository, passwordEncoder, "admin", "admin123",
                    "admin@company.com", Role.ADMIN);
            saveUser(userRepository, passwordEncoder, "user1", "user123",
                    "user1@company.com", Role.USER);
        };
    }

    private Department saveDepartment(DepartmentRepository repo, String name, String description) {
        Department dept = new Department();
        dept.setName(name);
        dept.setDescription(description);
        return repo.save(dept);
    }

    private void saveEmployee(EmployeeRepository repo, String code, String name,
                              String email, Department department) {
        Employee employee = new Employee();
        employee.setEmployeeCode(code);
        employee.setName(name);
        employee.setEmail(email);
        employee.setDepartment(department);
        repo.save(employee);
    }

    private void saveUser(UserRepository repo, PasswordEncoder encoder,
                          String username, String password, String email, Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(password));
        user.setEmail(email);
        user.setRole(role);
        repo.save(user);
    }
}
