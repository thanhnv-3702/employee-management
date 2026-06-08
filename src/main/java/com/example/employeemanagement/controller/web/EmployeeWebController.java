package com.example.employeemanagement.controller.web;

import com.example.employeemanagement.dto.request.EmployeeCreateRequest;
import com.example.employeemanagement.dto.request.EmployeeUpdateRequest;
import com.example.employeemanagement.service.DepartmentService;
import com.example.employeemanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/employees")
public class EmployeeWebController {

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;

    public EmployeeWebController(EmployeeService employeeService, DepartmentService departmentService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
    }

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "employees/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("employeeRequest", new EmployeeCreateRequest());
        model.addAttribute("departments", departmentService.getAllDepartments());
        return "employees/add";
    }

    @PostMapping("/add")
    public String add(
            @Valid @ModelAttribute("employeeRequest") EmployeeCreateRequest request,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("departments", departmentService.getAllDepartments());
            return "employees/add";
        }
        try {
            employeeService.createEmployee(request);
            return "redirect:/employees/list";
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("departments", departmentService.getAllDepartments());
            return "employees/add";
        }
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        var employee = employeeService.getEmployeeById(id);
        EmployeeUpdateRequest request = new EmployeeUpdateRequest();
        request.setName(employee.getName());
        request.setEmail(employee.getEmail());
        request.setDepartmentId(employee.getDepartmentId());

        model.addAttribute("employeeId", id);
        model.addAttribute("employeeRequest", request);
        model.addAttribute("departments", departmentService.getAllDepartments());
        return "employees/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(
            @PathVariable Long id,
            @Valid @ModelAttribute("employeeRequest") EmployeeUpdateRequest request,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("employeeId", id);
            model.addAttribute("departments", departmentService.getAllDepartments());
            return "employees/edit";
        }
        try {
            employeeService.updateEmployee(id, request);
            return "redirect:/employees/list";
        } catch (RuntimeException ex) {
            model.addAttribute("employeeId", id);
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("departments", departmentService.getAllDepartments());
            return "employees/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return "redirect:/employees/list";
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long departmentId,
            Model model) {
        model.addAttribute("employees", employeeService.searchEmployees(name, departmentId));
        model.addAttribute("departments", departmentService.getAllDepartments());
        model.addAttribute("searchName", name);
        model.addAttribute("searchDepartmentId", departmentId);
        return "employees/search";
    }
}
