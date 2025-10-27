package com.myitzone.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class CompanyCreationResponse {
    private String companyName;
    private String urlSlug;
    private String adminUsername;
    private String adminPassword;
}