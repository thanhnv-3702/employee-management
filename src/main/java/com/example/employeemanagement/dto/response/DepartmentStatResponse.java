package com.example.employeemanagement.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class DepartmentStatResponse {

    private String departmentName;
    private long employeeCount;
}
