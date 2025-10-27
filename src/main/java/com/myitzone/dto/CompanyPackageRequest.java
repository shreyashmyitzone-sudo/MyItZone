package com.myitzone.dto;

import lombok.Data;

import java.util.List;

@Data
public class CompanyPackageRequest {
    private String companyName;
    private String contactEmail;
    private List<PackageSelection> selectedPackages;
}
