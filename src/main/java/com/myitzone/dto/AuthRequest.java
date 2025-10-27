package com.myitzone.dto;

import lombok.Data;

@Data
public class AuthRequest {
    private String username; // for Super Admin login
    private String email;    // for Company Representative login
    private String password;
    private String companySlug; // optional
}