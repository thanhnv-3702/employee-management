package com.example.employeemanagement.config;

import com.example.employeemanagement.dto.response.EmployeeResponse;
import com.example.employeemanagement.entity.Employee;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();
        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);

        modelMapper.typeMap(Employee.class, EmployeeResponse.class)
                .addMappings(mapper -> {
                    mapper.map(src -> src.getDepartment().getId(), EmployeeResponse::setDepartmentId);
                    mapper.map(src -> src.getDepartment().getName(), EmployeeResponse::setDepartmentName);
                });

        return modelMapper;
    }
}
