package com.example.employeemanagement.controller.api;

import com.example.employeemanagement.dto.response.ApiResponse;
import com.example.employeemanagement.dto.response.DepartmentStatResponse;
import com.example.employeemanagement.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
public class ReportApiController {

    private final ReportService reportService;

    public ReportApiController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/total")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getTotal() {
        long total = reportService.getTotalEmployeeCount();
        return ResponseEntity.ok(ApiResponse.success(Map.of("total", total)));
    }

    @GetMapping("/by-department")
    public ResponseEntity<ApiResponse<List<DepartmentStatResponse>>> getByDepartment() {
        return ResponseEntity.ok(ApiResponse.success(reportService.getEmployeeCountByDepartment()));
    }
}
