package com.myitzone.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
    private String companySlug; // optional for future
}

