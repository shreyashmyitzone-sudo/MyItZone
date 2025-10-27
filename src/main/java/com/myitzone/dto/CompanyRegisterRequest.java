package com.myitzone.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CompanyRegisterRequest {
    @NotBlank
    private String companyName;

    @NotBlank
    @Email
    private String contactEmail; // used as user username

    private String contactPerson;
    private String phone;

    @NotBlank
    private String password; // user's chosen password
}

