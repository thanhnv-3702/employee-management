package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.request.EmployeeCreateRequest;
import com.example.employeemanagement.dto.request.EmployeeUpdateRequest;
import com.example.employeemanagement.dto.response.EmployeeResponse;
import com.example.employeemanagement.entity.Department;
import com.example.employeemanagement.entity.Employee;
import com.example.employeemanagement.exception.DuplicateEmailException;
import com.example.employeemanagement.exception.ResourceNotFoundException;
import com.example.employeemanagement.repository.DepartmentRepository;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final UtilityService utilityService;
    private final ModelMapper modelMapper;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            UtilityService utilityService,
            ModelMapper modelMapper) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.utilityService = utilityService;
        this.modelMapper = modelMapper;
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        return toResponse(employee);
    }

    @CacheEvict(value = "employeeCount", key = "'total'")
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email already exists: " + request.getEmail());
        }

        Department department = findDepartmentOrThrow(request.getDepartmentId());

        Employee employee = new Employee();
        employee.setEmployeeCode(utilityService.generateEmployeeCode());
        employee.setName(utilityService.normalizeEmployeeName(request.getName()));
        employee.setEmail(request.getEmail().trim().toLowerCase());
        employee.setDepartment(department);

        Employee saved = employeeRepository.save(employee);
        log.info("Employee created: id={}, name={}", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    @CacheEvict(value = "employeeCount", key = "'total'")
    public EmployeeResponse updateEmployee(Long id, EmployeeUpdateRequest request) {
        Employee employee = findEmployeeOrThrow(id);

        if (employeeRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new DuplicateEmailException("Email already exists: " + request.getEmail());
        }

        Department department = findDepartmentOrThrow(request.getDepartmentId());

        employee.setName(utilityService.normalizeEmployeeName(request.getName()));
        employee.setEmail(request.getEmail().trim().toLowerCase());
        employee.setDepartment(department);

        Employee saved = employeeRepository.save(employee);
        log.info("Employee updated: id={}, name={}", saved.getId(), saved.getName());
        return toResponse(saved);
    }

    @CacheEvict(value = "employeeCount", key = "'total'")
    public void deleteEmployee(Long id) {
        Employee employee = findEmployeeOrThrow(id);
        employeeRepository.delete(employee);
        log.info("Employee deleted: id={}", id);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> searchEmployees(String name, Long departmentId) {
        List<Employee> employees;

        boolean hasName = name != null && !name.isBlank();
        boolean hasDept = departmentId != null;

        if (hasName && hasDept) {
            employees = employeeRepository.findByNameContainingIgnoreCaseAndDepartmentId(
                    name.trim(), departmentId);
        } else if (hasName) {
            employees = employeeRepository.findByNameContainingIgnoreCase(name.trim());
        } else if (hasDept) {
            employees = employeeRepository.findByDepartmentId(departmentId);
        } else {
            employees = employeeRepository.findAll();
        }

        return employees.stream().map(this::toResponse).toList();
    }

    private Employee findEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    private Department findDepartmentOrThrow(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
    }

    private EmployeeResponse toResponse(Employee employee) {
        return modelMapper.map(employee, EmployeeResponse.class);
    }
}
