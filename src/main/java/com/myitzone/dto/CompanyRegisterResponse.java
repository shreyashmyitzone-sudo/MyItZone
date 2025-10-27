package com.myitzone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CompanyRegisterResponse {
    private String message;
    private String companySlug;
    private String username;
}
