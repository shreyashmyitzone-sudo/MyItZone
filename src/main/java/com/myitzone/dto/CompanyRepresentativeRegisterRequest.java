package com.myitzone.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class CompanyRepresentativeRegisterRequest {
    private String username;
    private String password;
    private String companyName;
    private String address;
    private String typeOfBusiness;
    private String contactPerson;
    private String contactNumber;
    private String email;
    private LocalDate fromDate;  // Add this
    private LocalDate toDate;    // Add this
}
