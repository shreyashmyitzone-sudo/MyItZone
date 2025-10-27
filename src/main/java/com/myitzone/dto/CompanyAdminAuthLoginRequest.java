package com.myitzone.dto;

import lombok.Data;

@Data
public class CompanyAdminAuthLoginRequest {
    private String username;
    private String password;
}
