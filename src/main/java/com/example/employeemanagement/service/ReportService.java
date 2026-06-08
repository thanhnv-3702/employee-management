package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.response.DepartmentStatResponse;
import com.example.employeemanagement.repository.EmployeeRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final EmployeeRepository employeeRepository;

    public ReportService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Cacheable(value = "employeeCount", key = "'total'")
    public long getTotalEmployeeCount() {
        return employeeRepository.count();
    }

    public List<DepartmentStatResponse> getEmployeeCountByDepartment() {
        return employeeRepository.countEmployeesByDepartment().stream()
                .map(row -> DepartmentStatResponse.builder()
                        .departmentName((String) row[0])
                        .employeeCount((Long) row[1])
                        .build())
                .toList();
    }
}
