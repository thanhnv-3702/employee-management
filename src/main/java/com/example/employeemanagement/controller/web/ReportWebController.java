package com.example.employeemanagement.controller.web;

import com.example.employeemanagement.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/employees")
public class ReportWebController {

    private final ReportService reportService;

    public ReportWebController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/statistics")
    public String statistics(Model model) {
        model.addAttribute("totalCount", reportService.getTotalEmployeeCount());
        model.addAttribute("departmentStats", reportService.getEmployeeCountByDepartment());
        return "reports/statistics";
    }
}
