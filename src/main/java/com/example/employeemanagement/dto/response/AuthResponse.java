package com.example.employeemanagement.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {

    private String token;
    private String tokenType;
    private String username;
    private String role;
    private long expiresIn;
}
